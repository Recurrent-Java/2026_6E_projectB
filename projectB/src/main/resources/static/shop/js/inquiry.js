// ========================================
// お問い合わせ内容の文字数カウント
// ========================================

document.addEventListener("DOMContentLoaded", function () {

    const content = document.getElementById("content");
    const contentCount = document.getElementById("contentCount");

    // 対象の要素が存在しない場合は処理しない
    if (!content || !contentCount) {
        return;
    }

    // 文字数を更新する処理
    function updateCount() {
        contentCount.textContent =
            content.value.length + " / 1000文字";
    }

    // 入力・削除時に文字数を更新
    content.addEventListener("input", updateCount);

    // 初期表示時にも文字数を更新
    updateCount();
});