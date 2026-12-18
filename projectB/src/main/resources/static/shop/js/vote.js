/* ===== 投票確認ポップアップ（D担当） ===== */

(() => {

    // ===== 未ログイン時の投票案内 =====
    const loginDialog =
        document.getElementById('voteLoginDialog');

    if (loginDialog) {

        // ランキング・商品詳細の投票ボタンを取得
        const loginButtons =
            document.querySelectorAll(
                'a.ranking-vote, a.vote-btn'
            );

        loginButtons.forEach(button => {

            button.addEventListener('click', event => {

                // ログイン画面への直接遷移を停止
                event.preventDefault();

                // ログイン案内を表示
                loginDialog.showModal();
            });
        });

        // 閉じるボタン
        document.getElementById('voteLoginCancel')
            .addEventListener('click', () => {
                loginDialog.close();
            });

        return;
    }

    // ===== ログイン中の投票確認 =====
    const dialog = document.getElementById('voteDialog');

    if (!dialog) return;

    // 投票券残枚数
    const count = Number(dialog.dataset.count);

    const confirmButton =
        dialog.querySelector('#voteConfirm');

    const buttons =
        document.querySelectorAll('button[data-vote-name]');

    // 投票対象のフォーム
    let form = null;

    // 投票ボタンを押したとき
    buttons.forEach(button => {

        button.disabled = false;

        button.addEventListener('click', () => {

            form = button.form;

            // 投票券がある場合
            if (confirmButton) {

                const productName = button.dataset.voteName;

                dialog.querySelector('#voteQuestion').textContent =
                    '「' + productName
                    + '」に投票券を1枚使って投票しますか？';

                dialog.querySelector('#voteBalance').textContent =
                    '残り ' + count + '枚 → '
                    + (count - 1) + '枚';
            }

            // ポップアップを表示
            dialog.showModal();
        });
    });

    // キャンセル・閉じる
    dialog.querySelector('#voteCancel').onclick = () => {
        dialog.close();
    };

    // 投票を確定
    if (confirmButton) {

        confirmButton.onclick = () => {

            if (!form || count < 1) return;

            const target = form;
            form = null;

            dialog.close();

            // 連続クリック防止
            buttons.forEach(button => {
                button.disabled = true;
            });

            // 既存の投票フォームを送信
            target.requestSubmit();
        };
    }

})();