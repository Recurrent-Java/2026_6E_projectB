// HTMLの読み込み完了後に実行
document.addEventListener("DOMContentLoaded", function() {

    // キャンセル確認モーダルの要素を取得
    const cancelModal = document.getElementById("cancelModal");
    const cancelOrderForm = document.getElementById("cancelOrderForm");
    const cancelOrderId = document.getElementById("cancelOrderId");
    const cancelOrderNumber = document.getElementById("cancelOrderNumber");
    const cancelOrderedAt = document.getElementById("cancelOrderedAt");
    const cancelOrderSummary = document.getElementById("cancelOrderSummary");
    const cancelTicketCount = document.getElementById("cancelTicketCount");
    const cancelBackButton = document.getElementById("cancelBackButton");
    const cancelSubmitButton = document.getElementById("cancelSubmitButton");

    // トースト通知の要素を取得
    const orderToast = document.getElementById("orderToast");

    // 二重送信防止用フラグ
    let isProcessing = false;

    // 金額を表示用に整形
    function formatPrice(price) {
        return "¥" + Number(price).toLocaleString("ja-JP");
    }

    // キャンセル確認モーダルを表示
    document.querySelectorAll(".order-cancel-button").forEach(function(button) {

        button.addEventListener("click", function() {

            if (isProcessing) {
                return;
            }

            // 対象の注文情報を取得
            const orderId = button.dataset.orderId;
            const orderedAt = button.dataset.orderedAt;
            const totalQuantity = button.dataset.totalQuantity;
            const totalAmount = button.dataset.totalAmount;

            // モーダルに注文情報を設定
            cancelOrderId.value = orderId;
            cancelOrderNumber.textContent = orderId;
            cancelOrderedAt.textContent = orderedAt;

            cancelOrderSummary.textContent =
                totalQuantity + "点／合計 " + formatPrice(totalAmount);

            // 付与予定の投票券枚数を設定
            cancelTicketCount.textContent = totalQuantity;

            cancelModal.showModal();

        });

    });

    // 戻るボタンでモーダルを閉じる
    cancelBackButton.addEventListener("click", function() {

        if (!isProcessing) {
            cancelModal.close();
        }

    });

    // キャンセル処理中はEscキーで閉じない
    cancelModal.addEventListener("cancel", function(event) {

        if (isProcessing) {
            event.preventDefault();
        }

    });

    // キャンセル処理の二重送信を防止
    cancelOrderForm.addEventListener("submit", function(event) {

        if (isProcessing) {
            event.preventDefault();
            return;
        }

        isProcessing = true;

        cancelBackButton.disabled = true;
        cancelSubmitButton.disabled = true;
        cancelSubmitButton.textContent = "処理中...";

    });

    // ブラウザの戻る操作などで復元された場合に初期化
    window.addEventListener("pageshow", function(event) {

        if (event.persisted) {

            isProcessing = false;

            cancelBackButton.disabled = false;
            cancelSubmitButton.disabled = false;
            cancelSubmitButton.textContent = "キャンセルする";

            if (cancelModal.open) {
                cancelModal.close();
            }

        }

    });

    // キャンセル完了時のトースト通知
    if (orderToast && orderToast.dataset.message) {

        orderToast.textContent = orderToast.dataset.message;

        // 同じメッセージの再表示を防止
        orderToast.removeAttribute("data-message");

        orderToast.classList.add("show");

        // 3秒後にトーストを非表示
        setTimeout(function() {

            orderToast.classList.remove("show");

        }, 3000);

    }

});