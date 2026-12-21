// HTMLの読み込みが完了したら実行
document.addEventListener("DOMContentLoaded", function() {

    /* =========================================================
       商品詳細・原材料アレルギーのタブ切り替え
       ========================================================= */

    // タブボタンをすべて取得
    const tabs = document.querySelectorAll(".product-tab");

    // タブを切り替える処理
    function switchTab(selectedTab) {

        tabs.forEach(function(tab) {

            // タブに対応する表示パネルのIDを取得
            const panelId = tab.getAttribute("aria-controls");

            // 表示パネルを取得
            const panel = document.getElementById(panelId);

            // 選択されたタブか確認
            const isActive = tab === selectedTab;

            // 選択中のデザインを切り替える
            tab.classList.toggle("active", isActive);

            // 選択状態を設定
            tab.setAttribute("aria-selected", String(isActive));

            // キーボード操作用の設定
            tab.tabIndex = isActive ? 0 : -1;

            // 対応するパネルの表示・非表示
            if (panel) {
                panel.hidden = !isActive;
                panel.setAttribute("role", "tabpanel");
                panel.setAttribute("aria-labelledby", tab.id);
            }

        });
    }

    // タブが存在する場合だけ、タブの処理を設定する
    if (tabs.length > 0) {

        // タブがクリックされたとき
        tabs.forEach(function(tab, index) {

            tab.addEventListener("click", function() {
                switchTab(tab);
            });

            // キーボードでのタブ切り替え
            tab.addEventListener("keydown", function(event) {

                let nextIndex = index;

                if (event.key === "ArrowRight") {
                    nextIndex = (index + 1) % tabs.length;

                } else if (event.key === "ArrowLeft") {
                    nextIndex = (index - 1 + tabs.length) % tabs.length;

                } else if (event.key === "Home") {
                    nextIndex = 0;

                } else if (event.key === "End") {
                    nextIndex = tabs.length - 1;

                } else {
                    return;
                }

                event.preventDefault();

                switchTab(tabs[nextIndex]);
                tabs[nextIndex].focus();
            });
        });

        // アレルギー注意文のリンクを押した場合
        const allergyLinks =
            document.querySelectorAll('a[href="#allergy-detail"]');

        allergyLinks.forEach(function(link) {

            link.addEventListener("click", function() {

                const allergyTab =
                    document.getElementById("allergy-tab");

                if (allergyTab) {
                    switchTab(allergyTab);
                }

            });
        });

        // 初期表示するタブ
        if (window.location.hash === "#allergy-detail") {

            switchTab(document.getElementById("allergy-tab"));

        } else {

            switchTab(tabs[0]);

        }
    }

    /* =========================================================
       数量の −・＋ ボタン（1より小さくはならない・上限なし）
       ========================================================= */
    document.querySelectorAll(".qty").forEach(function(box) {

        const input = box.querySelector("input");

        box.querySelector(".qty-minus").addEventListener("click", function() {
            input.value = Math.max(1, (parseInt(input.value, 10) || 1) - 1);
        });

        box.querySelector(".qty-plus").addEventListener("click", function() {
            input.value = (parseInt(input.value, 10) || 0) + 1;
        });
    });

    /* =========================================================
       カートに追加（画面を移動せずに送る）
       ・成功：ヘッダーのカート点数を cartCount に書き換え、通知を表示
       ・失敗（入力エラーなど）：message を通知で表示
       ・未ログイン：ログイン画面へ移動
       ・送信中はボタンを押せないようにする（二重送信防止）
       ========================================================= */

    // 画面下の通知（共通の showToast があればそれを使う）
    let toastTimer = null;
    function showMessage(message) {

        if (typeof window.showToast === "function") {
            window.showToast(message);
            return;
        }

        let toast = document.querySelector(".toast");
        if (!toast) {
            toast = document.createElement("div");
            toast.className = "toast";
            toast.setAttribute("role", "status");
            toast.setAttribute("aria-live", "polite");
            document.body.appendChild(toast);
        }
        toast.textContent = message;
        toast.classList.remove("show");
        requestAnimationFrame(function() {
            requestAnimationFrame(function() {
                toast.classList.add("show");
            });
        });
        clearTimeout(toastTimer);
        toastTimer = setTimeout(function() {
            toast.classList.remove("show");
        }, 2600);
    }

    // ヘッダーのカート点数を書き換える
    function updateCartCount(count) {

        const cartLink = document.querySelector('.hd-actions a[href$="/cart"]');
        if (!cartLink) {
            return;
        }

        let badge = cartLink.querySelector(".badge");

        if (count > 0) {
            if (!badge) {
                badge = document.createElement("span");
                badge.className = "badge";
                cartLink.appendChild(badge);
            }
            badge.textContent = count;
        } else if (badge) {
            badge.remove();
        }
    }

    const cartForm = document.querySelector(".cart-form");

    if (cartForm) {

        const cartButton = cartForm.querySelector('[type="submit"]');
        let sending = false;

        cartForm.addEventListener("submit", async function(event) {

            // 通常の送信（画面の移動）はしない
            event.preventDefault();

            // 送信中なら何もしない（二重送信防止）
            if (sending) {
                return;
            }
            sending = true;
            if (cartButton) {
                cartButton.disabled = true;
            }

            try {
                // productId・quantity・CSRFトークンを送る
                const response = await fetch(cartForm.action, {
                    method: "POST",
                    body: new FormData(cartForm),
                    headers: { "Accept": "application/json" },
                    redirect: "manual"   // ログイン画面への移動は、裏側では追いかけない
                });

                // 未ログイン → ログイン画面へ移動
                if (response.type === "opaqueredirect") {
                    location.href = cartForm.dataset.loginUrl || "/login";
                    return;
                }

                // セッション切れなど
                if (response.status === 401 || response.status === 403) {
                    showMessage("ページを再読み込みしてから、もう一度お試しください");
                    return;
                }

                const data = await response.json().catch(function() {
                    return {};
                });

                // 入力エラーなど（HTTP 400 または success が false）
                if (!response.ok || data.success === false) {
                    showMessage(data.message || "カートに追加できませんでした");
                    return;
                }

                // 成功
                updateCartCount(data.cartCount);
                showMessage(data.message || "カートに追加しました");

            } catch (error) {
                showMessage("通信に失敗しました。もう一度お試しください");

            } finally {
                sending = false;
                if (cartButton) {
                    cartButton.disabled = false;
                }
            }
        });
    }

});