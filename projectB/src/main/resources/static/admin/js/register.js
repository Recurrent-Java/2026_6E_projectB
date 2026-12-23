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
    const editForm = document.getElementById('adminEditForm');
    const editError = document.getElementById('adminEditError');
    const editSubmitButton = editForm.querySelector('button[type="submit"]');

    let editSubmitting = false;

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
    // 編集エラー表示のリセット
    // ========================================

    function clearEditError() {

        editError.textContent = '';
        editError.hidden = true;

        editCurrentPassword.classList.remove('is-error');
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

            const username = usernameInput.value;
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

            // 半角英数字・アンダーバー3〜20文字
            if (!/^[a-zA-Z0-9_]{3,20}$/.test(username)) {

                window.showToast(
                    'ユーザー名は半角英数字・アンダーバー3〜20文字で入力してください。',
                    false
                );

                usernameInput.focus();
                return;
            }

            // パスワード変更時の入力条件確認
            if (password !== '') {

                const passwordPattern =
                    /^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,}$/;

                if (!passwordPattern.test(password)) {

                    window.showToast(
                        'パスワードは8文字以上で、英大文字・英小文字・数字を含めてください。',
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

            clearEditError();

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
    // 管理者編集フォームの送信
    // ========================================

    editForm.addEventListener('submit', async event => {

        // 通常のフォーム送信を停止
        event.preventDefault();

        // 二重送信を防止
        if (editSubmitting) {
            return;
        }

        clearEditError();

        editSubmitting = true;
        editSubmitButton.disabled = true;
        cancelEdit.disabled = true;

        try {

            // CSRFトークンを含むフォーム情報を取得
            const formData = new URLSearchParams(
                new FormData(editForm)
            );

            // サーバーへ編集内容を送信
            const response = await fetch(editForm.action, {

                method: 'POST',

                headers: {
                    'Accept': 'application/json'
                },

                body: formData
            });

            // セッション切れなどによる画面遷移
            if (response.redirected) {

                window.location.assign(response.url);
                return;
            }

            // JSON形式以外のエラーへの対応
            const contentType =
                response.headers.get('content-type') || '';

            if (!contentType.includes('application/json')) {

                throw new Error('予期しない応答');
            }

            const result = await response.json();

            // 更新成功
            if (response.ok && result.redirectUrl) {

                window.location.assign(result.redirectUrl);
                return;
            }

            // 入力エラー・本人確認エラー
            editError.textContent =
                result.message || '管理者情報を更新できませんでした。';

            editError.hidden = false;

            editCurrentPassword.classList.add('is-error');

            // 本人確認パスワードだけクリア
            editCurrentPassword.value = '';

            editCurrentPassword.focus();

        } catch (error) {

            // 通信エラー
            editError.textContent =
                '更新結果を確認できませんでした。一覧を確認してから再実行してください。';

            editError.hidden = false;

            editCurrentPassword.value = '';
            editCurrentPassword.focus();

        } finally {

            editSubmitting = false;
            editSubmitButton.disabled = false;
            cancelEdit.disabled = false;
        }

    });

    // ========================================
    // 編集モーダルのキャンセル
    // ========================================

    cancelEdit.addEventListener('click', () => {

        if (!editSubmitting) {
            editModal.close();
        }
    });

    // 通信中はEscキーによる閉じ操作も防止
    editModal.addEventListener('cancel', event => {

        if (editSubmitting) {
            event.preventDefault();
        }
    });

    editModal.addEventListener('close', () => {

        editAdminId.value = '';
        editUsername.value = '';
        editPassword.value = '';
        editCurrentPassword.value = '';

        clearEditError();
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