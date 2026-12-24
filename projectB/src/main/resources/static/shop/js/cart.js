document.addEventListener("DOMContentLoaded", () => {

    // カート画面の要素を取得
    const cartLayout = document.getElementById("cartLayout");
    const cartEmpty = document.getElementById("cartEmpty");
    const cartTotalQuantity = document.getElementById("cartTotalQuantity");
    const cartSubtotal = document.getElementById("cartSubtotal");
    const cartTotalPrice = document.getElementById("cartTotalPrice");
    const cartErrorMessage = document.getElementById("cartErrorMessage");
    const cartCheckoutButton = document.getElementById("cartCheckoutButton");
    const cartToast = document.getElementById("cartToast");

    // 削除確認モーダルの要素を取得
    const deleteModal = document.getElementById("deleteModal");
    const deleteMessage = document.getElementById("deleteMessage");
    const deleteCartId = document.getElementById("deleteCartId");
    const deleteCartForm = document.getElementById("deleteCartForm");
    const deleteCancelButton = document.getElementById("deleteCancelButton");

    // 通信状態とトースト通知のタイマー
    let isProcessing = false;
    let toastTimer = null;

    // 金額を日本円の表示形式に変換
    function formatPrice(price) {

        return "¥" + Number(price).toLocaleString("ja-JP");
    }

    // トースト通知を表示
    function showToast(message) {

        clearTimeout(toastTimer);

        cartToast.textContent = message;
        cartToast.classList.add("show");

        toastTimer = setTimeout(() => {

            cartToast.classList.remove("show");

        }, 3000);
    }

    // エラーメッセージを表示
    function showError(message) {

        cartErrorMessage.textContent = message;
        cartErrorMessage.hidden = false;
    }

    // エラーメッセージを非表示
    function clearError() {

        cartErrorMessage.textContent = "";
        cartErrorMessage.hidden = true;
    }

    // 通信中のボタン操作を制御
    function setProcessing(processing) {

        isProcessing = processing;

        document.querySelectorAll(".cart-item").forEach(item => {

            const quantity = Number(
                item.querySelector(".cart-quantity-value").textContent
            );

            const minusButton = item.querySelector(
                ".cart-minus-form button"
            );

            const plusButton = item.querySelector(
                ".cart-plus-form button"
            );

            const deleteButton = item.querySelector(
                ".cart-delete-button"
            );

            minusButton.disabled = processing || quantity <= 1;

            // 1商品50個まで（CartService.MAX_QUANTITY_PER_ITEM と同じ値）
            plusButton.disabled =
                processing || quantity >= 50;

            deleteButton.disabled = processing;
        });

        deleteCartForm.querySelector("button").disabled = processing;

        deleteCancelButton.disabled = processing;

        cartCheckoutButton.setAttribute(
            "aria-disabled", String(processing)
        );
    }

    // 通信中の注文手続きへの遷移を防止
    cartCheckoutButton.addEventListener("click", event => {

        if (isProcessing) {

            event.preventDefault();
        }
    });

    // Ajaxでフォームを送信
    async function sendRequest(form) {

        // CSRFトークンを含むフォームデータを取得
        const formData = new FormData(form);

        const response = await fetch(form.action, {

            method: "POST",

            headers: {
                "Accept": "application/json"
            },

            body: new URLSearchParams(formData),

            credentials: "same-origin"
        });

        // ログイン画面などへのリダイレクトを確認
        if (response.redirected) {

            throw new Error(
                "ログイン状態を確認してから、再度お試しください。"
            );
        }

        // 認証・アクセス権限エラー
        if (response.status === 401 || response.status === 403) {

            throw new Error(
                "ログイン状態を確認してから、再度お試しください。"
            );
        }

        // JSON形式のレスポンスであることを確認
        const contentType =
            response.headers.get("content-type") || "";

        if (!contentType.includes("application/json")) {

            throw new Error("サーバーとの通信に失敗しました。");
        }

        const data = await response.json();

        // 処理結果を確認
        if (!response.ok || !data.success) {

            throw new Error(
                data.message || "処理に失敗しました。"
            );
        }

        return data;
    }

    // ヘッダーのカート点数を更新
    function updateHeaderCartCount(cartCount) {

        // 共通ヘッダーのカートリンクを取得
        const cartLink = document.querySelector(
            '.hd-actions a.ic-btn[href$="/cart"]'
        );

        // カートリンクが存在しない場合は処理を終了
        if (!cartLink) {

            return;
        }

        // カート点数のバッジを取得
        let cartBadge = cartLink.querySelector(".badge");

        // カートが空の場合はバッジを削除
        if (cartCount === 0) {

            if (cartBadge) {

                cartBadge.remove();
            }

            return;
        }

        // バッジが存在しない場合は新規作成
        if (!cartBadge) {

            cartBadge = document.createElement("span");
            cartBadge.className = "badge";

            cartLink.appendChild(cartBadge);
        }

        // 最新の商品点数を反映
        cartBadge.textContent = cartCount;
    }

    // 最新のカート情報を画面に反映
    function updateCart(data) {

        // 商品IDごとのカート情報を取得
        const items = new Map(

            data.items.map(item => [
                String(item.cartId), item
            ])
        );

        // 商品ごとの表示を更新
        document.querySelectorAll(".cart-item").forEach(row => {

            const cartId = row.dataset.cartId;
            const item = items.get(cartId);

            // 削除された商品を画面から取り除く
            if (!item) {

                row.remove();
                return;
            }

            // 現在の数量を更新
            row.querySelector(".cart-quantity-value").textContent =
                item.quantity;

            // 商品ごとの小計を更新
            row.querySelector(".cart-item-price").textContent =
                formatPrice(item.subtotal);

            // 数量変更フォームの送信値を更新
            row.querySelector(
                '.cart-minus-form input[name="quantity"]'
            ).value = item.quantity - 1;

            row.querySelector(
                '.cart-plus-form input[name="quantity"]'
            ).value = item.quantity + 1;
        });

        // 商品点数を更新
        cartTotalQuantity.textContent =
            data.totalQuantity + "点";

        // 小計を更新
        cartSubtotal.textContent =
            formatPrice(data.totalPrice);

        // 合計金額を更新
        cartTotalPrice.textContent =
            formatPrice(data.totalPrice);

        // ヘッダーのカート点数を更新
        updateHeaderCartCount(data.cartCount);

        // カートが空の場合は表示を切り替える
        cartLayout.hidden = data.empty;
        cartEmpty.hidden = !data.empty;
    }

    // 数量変更フォームの送信処理
    document.querySelectorAll(".cart-update-form").forEach(form => {

        form.addEventListener("submit", async event => {

            event.preventDefault();

            // 通信中の連続操作を防止
            if (isProcessing) {

                return;
            }

            clearError();
            setProcessing(true);

            try {

                // 数量変更処理を実行
                const data = await sendRequest(form);

                // 最新のカート情報を反映
                updateCart(data);

            } catch (error) {

                showError(error.message);

            } finally {

                setProcessing(false);
            }
        });
    });

    // 削除確認モーダルを開く
    document.querySelectorAll(".cart-delete-button").forEach(button => {

        button.addEventListener("click", () => {

            if (isProcessing) {

                return;
            }

            deleteCartId.value = button.dataset.cartId;

            deleteMessage.textContent =
                "「" + button.dataset.productName
                + "」をカートから削除しますか？";

            deleteModal.showModal();
        });
    });

    // 削除確認モーダルを閉じる
    deleteCancelButton.addEventListener("click", () => {

        if (!isProcessing) {

            deleteModal.close();
        }
    });

    // 通信中にEscキーでモーダルを閉じることを防止
    deleteModal.addEventListener("cancel", event => {

        if (isProcessing) {

            event.preventDefault();
        }
    });

    // 商品削除フォームの送信処理
    deleteCartForm.addEventListener("submit", async event => {

        event.preventDefault();

        if (isProcessing) {

            return;
        }

        clearError();
        setProcessing(true);

        try {

            // 商品削除処理を実行
            const data = await sendRequest(deleteCartForm);

            // モーダルを閉じる
            deleteModal.close();

            // 最新のカート情報を反映
            updateCart(data);

            // 削除完了メッセージを表示
            showToast(data.message);

        } catch (error) {

            deleteModal.close();
            showError(error.message);

        } finally {

            setProcessing(false);
        }
    });

});