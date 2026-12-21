/* =====================================================================
   グローバルナビのプルダウン（fragments/shop.html の header で読み込む）
   ・「地域からスイーツを探す」「スイーツの種類から探す」をクリック（タップ）すると開く
   ・もう一度クリックすると閉じる（ほかのメニューを開くと、前のメニューは閉じる）
   ・ナビの外をクリック／Esc キーで閉じる
   通知（トースト）
   ・footer の .toast があれば、下からふわっと出して約2.6秒で消す
   ・ほかのJSからは showToast('メッセージ') で出せる
   ===================================================================== */
(function() {
    function closeMenus(except) {
        document.querySelectorAll('.gn-item.open').forEach(li => {
            if (li === except) return;
            li.classList.remove('open');
            const top = li.querySelector('.gn-top');
            if (top) top.setAttribute('aria-expanded', 'false');
        });
    }

    document.addEventListener('click', e => {
        const top = e.target.closest('.gn-item.has-sub > .gn-top');
        if (top) {
            e.preventDefault();   // リンク先へは移動せず、プルダウンを開閉する
            const li = top.parentElement;
            const open = !li.classList.contains('open');
            closeMenus(li);
            li.classList.toggle('open', open);
            top.setAttribute('aria-expanded', String(open));
            return;
        }
        if (!e.target.closest('.gnav')) closeMenus();
    });

    document.addEventListener('keydown', e => {
        if (e.key === 'Escape') closeMenus();
    });

    /* 通知（トースト） */
    let toastTimer = null;
    function showToast(message) {
        let toast = document.querySelector('.toast');
        if (!toast) {
            toast = document.createElement('div');
            toast.className = 'toast';
            toast.setAttribute('role', 'status');
            toast.setAttribute('aria-live', 'polite');
            document.body.appendChild(toast);
        }
        toast.textContent = message;
        toast.classList.remove('show');
        requestAnimationFrame(() => requestAnimationFrame(() => toast.classList.add('show')));
        clearTimeout(toastTimer);
        toastTimer = setTimeout(() => toast.classList.remove('show'), 2600);
    }
    window.showToast = showToast;

    // ほかの画面から移動してきたときの通知（Controller の addFlashAttribute("toast", …)）
    const firstToast = document.querySelector('.toast');
    if (firstToast && firstToast.textContent.trim() !== '') {
        showToast(firstToast.textContent.trim());
    }
})();