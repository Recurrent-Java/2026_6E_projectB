document.addEventListener('DOMContentLoaded', () => {

    // ========================================
    // 使用する要素の取得
    // ========================================

    const rows = document.querySelectorAll(
        '.admin-register-table tbody tr'
    );

    const deleteModal = document.getElementById('adminDeleteModal');
    const deleteAdminId = document.getElementById('deleteAdminId');
    const deleteMessage = document.getElementById('adminDeleteMessage');
    const deleteCurrentPassword = document.getElementById('deleteCurrentPassword');
    const cancelDelete = document.getElementById('cancelAdminDelete');

    const editModal = document.getElementById('adminEditModal');
    const editAdminId = document.getElementById('editAdminId');
    const editUsername = document.getElementById('editUsername');
    const editPassword = document.getElementById('editPassword');
    const editMessage = document.getElementById('adminEditMessage');
    const editCurrentPassword = document.getElementById('editCurrentPassword');
    const cancelEdit = document.getElementById('cancelAdminEdit');


    // ========================================
    // 通常表示と編集表示の切り替え
    // ========================================

    function setEditing(row, editing) {

        row.querySelectorAll('.admin-view').forEach(element => {
            element.hidden = editing;
        });

        row.querySelectorAll('.admin-edit').forEach(element => {
            element.hidden = !editing;
        });

        row.dataset.editing = String(editing);
    }


    // ========================================
    // 編集内容のリセット
    // ========================================

    function resetEditing(row) {

        row.querySelector('.edit-username').value =
            row.dataset.adminName;

        row.querySelector('.edit-password').value = '';

        setEditing(row, false);
    }


    // ========================================
    // 管理者一覧の各行の操作
    // ========================================

    rows.forEach(row => {

        const editButton = row.querySelector('.admin-edit-btn');
        const saveButton = row.querySelector('.admin-save-btn');
        const cancelButton = row.querySelector('.admin-cancel-btn');
        const deleteButton = row.querySelector('.admin-delete-btn');

        const usernameInput = row.querySelector('.edit-username');
        const passwordInput = row.querySelector('.edit-password');


        // 編集ボタン

        editButton.addEventListener('click', () => {

            // 他の行の編集状態を解除
            rows.forEach(otherRow => {
                if (otherRow !== row) {
                    resetEditing(otherRow);
                }
            });

            setEditing(row, true);
            usernameInput.focus();
        });


        // 取消ボタン

        cancelButton.addEventListener('click', () => {

            resetEditing(row);
        });


        // 保存ボタン

        saveButton.addEventListener('click', () => {

            const username = usernameInput.value.trim();
            const password = passwordInput.value;

            // ユーザー名の入力確認
            if (username === '') {

                window.showToast(
                    'ユーザー名を入力してください。',
                    false
                );

                usernameInput.focus();
                return;
            }

            if (username.length > 20) {

                window.showToast(
                    'ユーザー名は20文字以内で入力してください。',
                    false
                );

                usernameInput.focus();
                return;
            }

            // パスワード変更時の入力条件確認
            if (password !== '') {

                const passwordPattern =
                    /^(?=.*[a-zA-Z])(?=.*[0-9]).{8,}$/;

                if (!passwordPattern.test(password)) {

                    window.showToast(
                        'パスワードは英字と数字を含む8文字以上にしてください',
                        false
                    );

                    passwordInput.focus();
                    return;
                }

                if (new TextEncoder().encode(password).length > 72) {

                    window.showToast(
                        'パスワードは72バイト以内で入力してください。',
                        false
                    );

                    passwordInput.focus();
                    return;
                }
            }

            // 本人確認モーダルに編集内容を渡す
            editAdminId.value = row.dataset.adminId;
            editUsername.value = username;
            editPassword.value = password;

            editMessage.textContent =
                `管理者「${row.dataset.adminName}」を更新しますか？`;

            editCurrentPassword.value = '';

            editModal.showModal();
            editCurrentPassword.focus();
        });


        // 削除ボタン

        deleteButton.addEventListener('click', () => {

            if (deleteButton.disabled) {
                return;
            }

            deleteAdminId.value = row.dataset.adminId;

            deleteMessage.textContent =
                `管理者「${row.dataset.adminName}」を削除しますか？`;

            deleteCurrentPassword.value = '';

            // 前回のエラー表示を解除
            deleteCurrentPassword.classList.remove('is-error');

            const error = document.getElementById('adminDeleteError');

            if (error) {
                error.remove();
            }

            deleteModal.showModal();
            deleteCurrentPassword.focus();
        });


        // サーバー側で編集エラーが発生した場合
        // 編集状態を復元する

        if (row.dataset.editing === 'true') {

            setEditing(row, true);
        }

    });


    // ========================================
    // 編集モーダルのキャンセル
    // ========================================

    cancelEdit.addEventListener('click', () => {

        editModal.close();
    });

    editModal.addEventListener('close', () => {

        editAdminId.value = '';
        editUsername.value = '';
        editPassword.value = '';
        editCurrentPassword.value = '';
    });


    // ========================================
    // 削除モーダルのキャンセル
    // ========================================

    cancelDelete.addEventListener('click', () => {

        deleteModal.close();
    });

    deleteModal.addEventListener('close', () => {

        deleteAdminId.value = '';
        deleteCurrentPassword.value = '';

        deleteCurrentPassword.classList.remove('is-error');

        const error = document.getElementById('adminDeleteError');

        if (error) {
            error.remove();
        }
    });


    // ========================================
    // 削除エラー時のモーダル再表示
    // ========================================

    if (deleteModal.dataset.reopen === 'true') {

        const targetId = deleteModal.dataset.targetId;

        const targetRow = Array.from(rows).find(row =>
            row.dataset.adminId === targetId
        );

        if (targetRow) {

            deleteAdminId.value = targetId;

            deleteMessage.textContent =
                `管理者「${targetRow.dataset.adminName}」を削除しますか？`;

            deleteModal.showModal();
            deleteCurrentPassword.focus();

        } else {

            const error = document.getElementById('adminDeleteError');

            if (error) {
                window.showToast(error.textContent.trim(), true);
            }
        }
    }

});