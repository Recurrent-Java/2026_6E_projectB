/* =====================================================================
   グローバルナビのプルダウン（fragments/shop.html の header で読み込む）
   ・「地域からスイーツを探す」「スイーツの種類から探す」をクリック（タップ）すると開く
   ・もう一度クリックすると閉じる（ほかのメニューを開くと、前のメニューは閉じる）
   ・ナビの外をクリック／Esc キーで閉じる
   ===================================================================== */
(function () {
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
})();