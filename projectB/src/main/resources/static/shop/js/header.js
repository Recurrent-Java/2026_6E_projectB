/* =====================================================================
   グローバルナビのプルダウン（fragments/shop.html の header で読み込む）
   ・PC（マウス）… CSS だけでマウスを乗せると開く
   ・スマホ・タブレット（タップ）… 1回目のタップで開く、もう一度で閉じる
   ・ナビの外をタップ／Esc キーで閉じる
   ===================================================================== */
(function () {
  let lastPointer = '';
  document.addEventListener('pointerdown', e => { lastPointer = e.pointerType; }, true);

  /* マウスで操作しているか（タッチ操作のときは false） */
  function canHover() {
    return lastPointer !== 'touch' && lastPointer !== 'pen'
      && window.matchMedia('(hover: hover) and (pointer: fine)').matches;
  }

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
    if (top && !canHover()) {
      e.preventDefault();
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
