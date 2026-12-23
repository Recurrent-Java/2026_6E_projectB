/* ========================================
   管理者側 会員一覧
   削除確認・削除不可モーダル
======================================== */

document.addEventListener('DOMContentLoaded', () => {

    // ========================================
    // 使用する要素の取得
    // ========================================

    const modal = document.getElementById('deleteModal');
    const deleteUserId = document.getElementById('deleteUserId');
    const deleteMessage = document.getElementById('deleteMessage');
    const deleteDetail = document.getElementById('deleteDetail');
    const cancelDelete = document.getElementById('cancelDelete');
    const confirmDelete = document.getElementById('confirmDelete');

    const deleteButtons = document.querySelectorAll(
        '.user-table .user-delete-btn'
    );

    // ========================================
    // 削除ボタン
    // ========================================

    deleteButtons.forEach(button => {

        button.addEventListener('click', () => {

            // 退会済み会員は操作不可
            if (button.disabled) {
                return;
            }

            // 削除対象の会員情報を取得
            const userId = button.dataset.userId;
            const userName = button.dataset.userName;

            // 未発送注文数を取得
            const unshippedCount =
                Number(button.dataset.unshippedCount);

            // 未発送注文がある場合
            if (unshippedCount > 0) {

                deleteUserId.value = '';

                deleteMessage.textContent =
                    `会員「${userName}」は削除できません`;

                deleteDetail.textContent =
                    `発送前の注文（注文受付・発送準備中）が${unshippedCount}件あります。`;

                deleteDetail.hidden = false;

                confirmDelete.hidden = true;
                confirmDelete.disabled = true;

                cancelDelete.textContent = '閉じる';

            } else {

                // 通常の削除確認
                deleteUserId.value = userId;

                deleteMessage.textContent =
                    `会員「${userName}」を削除しますか？`;

                deleteDetail.textContent = '';
                deleteDetail.hidden = true;

                confirmDelete.hidden = false;
                confirmDelete.disabled = false;

                cancelDelete.textContent = 'キャンセル';
            }

            // モーダルを表示
            modal.showModal();

        });

    });

    // ========================================
    // 削除不可の場合のフォーム送信防止
    // ========================================

    modal.querySelector('form')
        .addEventListener('submit', event => {

            if (!deleteUserId.value
                    || confirmDelete.disabled) {

                event.preventDefault();
            }

        });

    // ========================================
    // モーダルを閉じる
    // ========================================

    cancelDelete.addEventListener('click', () => {

        modal.close();

    });

    // ========================================
    // モーダルを閉じたときの初期化
    // ========================================

    modal.addEventListener('close', () => {

        deleteUserId.value = '';
        deleteMessage.textContent = '';

        deleteDetail.textContent = '';
        deleteDetail.hidden = true;

        confirmDelete.hidden = false;
        confirmDelete.disabled = false;

        cancelDelete.textContent = 'キャンセル';

    });

});