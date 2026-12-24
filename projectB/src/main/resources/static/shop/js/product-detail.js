// HTMLの読み込みが完了したら実行
document.addEventListener("DOMContentLoaded", function() {

    /* =========================================================
       数量の −・＋ ボタン（1より小さくはならない・50より大きくはならない）
       ・50を超える数を入力したときは、自動で50にする
       ・上限の50は CartService.MAX_QUANTITY_PER_ITEM と同じ値
       ========================================================= */
    const MAX_QUANTITY = 50;

    document.querySelectorAll(".qty").forEach(function(box) {

        const input = box.querySelector("input");

        box.querySelector(".qty-minus").addEventListener("click", function() {
            input.value = Math.min(MAX_QUANTITY,
                Math.max(1, (parseInt(input.value, 10) || 1) - 1));
        });

        box.querySelector(".qty-plus").addEventListener("click", function() {
            input.value = Math.min(MAX_QUANTITY, (parseInt(input.value, 10) || 0) + 1);
        });

        // 50を超える数が入力されたら、自動で50にする
        input.addEventListener("change", function() {
            const value = parseInt(input.value, 10);
            if (value > MAX_QUANTITY) {
                input.value = MAX_QUANTITY;
            }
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

            // 50を超える数が直接入力されていたら、送る前に50にする
            // （Enterキーで送った場合や、とても大きな数を入れた場合も50にそろえる）
            const quantityInput = cartForm.querySelector('input[name="quantity"]');
            if (quantityInput && parseInt(quantityInput.value, 10) > MAX_QUANTITY) {
                quantityInput.value = MAX_QUANTITY;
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