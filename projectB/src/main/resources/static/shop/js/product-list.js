/* =====================================================================
   商品一覧（shop/product/list.html）の絞り込み
   ・チェックボックス・地域・並び順・キーワードの扱いを変えたら、すぐに検索し直す
   ・選択中の条件の × で、その条件だけ外して検索し直す
   ===================================================================== */
(function () {
  const form = document.getElementById('flt');
  if (!form) return;

  /* フォームの内容でURLを作って移動（空の項目と初期値は付けない） */
  function go(fd) {
    const params = new URLSearchParams();
    const keyword = (fd.get('keyword') || '').trim();
    for (const [name, value] of fd.entries()) {
      if (value === '') continue;
      if (name === 'mode' && (value === 'and' || keyword === '')) continue;
      if (name === 'sort' && value === 'rec') continue;
      if (name === 'keyword') { params.append(name, keyword); continue; }
      params.append(name, value);
    }
    const qs = params.toString();
    location.href = form.action + (qs ? '?' + qs : '');
  }

  /* 指定した条件を外した FormData */
  function without(name, value) {
    const fd = new FormData(form);
    if (value === undefined) {
      fd.delete(name);
    } else {
      const rest = fd.getAll(name).filter(v => v !== value);
      fd.delete(name);
      rest.forEach(v => fd.append(name, v));
    }
    if (name === 'keyword') fd.delete('mode');  // キーワードを外したら「すべて／いずれか」も戻す
    if (name === 'region') fd.delete('pref');   // 地方を外したら都道府県も外す
    return fd;
  }

  /* キーワード欄で Enter・検索ボタン */
  form.addEventListener('submit', e => {
    e.preventDefault();
    go(new FormData(form));
  });

  /* 入力を変えたらすぐ検索（キーワード欄は除く） */
  document.addEventListener('change', e => {
    const el = e.target;
    if (!(el.form === form) || el.name === 'keyword') return;
    const fd = new FormData(form);
    if (el.name === 'region') fd.delete('pref');  // 地方を変えたら都道府県の指定は外す
    if (el.name === 'mode' && (fd.get('keyword') || '').trim() === '') return;
    go(fd);
  });

  /* 選択中の条件の × */
  document.querySelectorAll('.chip-x[data-remove]').forEach(a => {
    a.addEventListener('click', e => {
      e.preventDefault();
      go(without(a.dataset.remove, a.dataset.value));
    });
  });

  /* 0件のとき「いずれかのキーワードを含む商品を探す」 */
  const orBtn = document.querySelector('[data-mode-or]');
  if (orBtn) {
    orBtn.addEventListener('click', () => {
      const fd = new FormData(form);
      fd.set('mode', 'or');
      go(fd);
    });
  }

  /* 「特定原材料に準ずるもの」にチェックがあるときは開いておく */
  const sub = form.querySelector('details.fg-sub');
  if (sub && sub.querySelector('input:checked')) sub.open = true;
})();
