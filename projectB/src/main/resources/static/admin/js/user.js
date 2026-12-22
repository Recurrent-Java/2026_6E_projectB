/* ========================================
   管理者側 会員一覧
   削除確認モーダル
======================================== */

document.addEventListener('DOMContentLoaded', () => {

    // 削除確認モーダルの要素を取得
    const modal = document.getElementById('deleteModal');
    const deleteUserId = document.getElementById('deleteUserId');
    const deleteMessage = document.getElementById('deleteMessage');
    const cancelDelete = document.getElementById('cancelDelete');

    // 会員一覧の削除ボタンを取得
    const deleteButtons = document.querySelectorAll(
        '.user-table .user-delete-btn'
    );

    // 削除ボタンを押したとき
    deleteButtons.forEach(button => {

        button.addEventListener('click', () => {

            // 削除対象の会員IDと氏名を取得
            const userId = button.dataset.userId;
            const userName = button.dataset.userName;

            // hidden項目に会員IDを設定
            deleteUserId.value = userId;

            // 削除確認メッセージを設定
            deleteMessage.textContent =
                `会員「${userName}」を削除しますか？`;

            // モーダルを表示
            modal.showModal();
        });
    });

    // キャンセルボタンを押したとき
    cancelDelete.addEventListener('click', () => {

        modal.close();
    });

    // モーダルを閉じたとき
    modal.addEventListener('close', () => {

        // 削除対象の情報をクリア
        deleteUserId.value = '';
        deleteMessage.textContent = '';
    });

});