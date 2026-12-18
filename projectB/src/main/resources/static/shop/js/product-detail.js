// HTMLの読み込みが完了したら実行
document.addEventListener("DOMContentLoaded", function() {

    // タブボタンをすべて取得
    const tabs = document.querySelectorAll(".product-tab");

    // タブが存在しない場合は処理を終了
    if (tabs.length === 0) {
        return;
    }

    // タブを切り替える処理
    function switchTab(selectedTab) {

        tabs.forEach(function(tab) {

            // タブに対応する表示パネルのIDを取得
            const panelId = tab.getAttribute("aria-controls");

            // 表示パネルを取得
            const panel = document.getElementById(panelId);

            // 選択されたタブか確認
            const isActive = tab === selectedTab;

            // 選択中のデザインを切り替える
            tab.classList.toggle("active", isActive);

            // 選択状態を設定
            tab.setAttribute("aria-selected", String(isActive));

            // キーボード操作用の設定
            tab.tabIndex = isActive ? 0 : -1;

            // 対応するパネルの表示・非表示
            if (panel) {
                panel.hidden = !isActive;
                panel.setAttribute("role", "tabpanel");
                panel.setAttribute("aria-labelledby", tab.id);
            }

        });
    }

    // タブがクリックされたとき
    tabs.forEach(function(tab, index) {

        tab.addEventListener("click", function() {
            switchTab(tab);
        });

        // キーボードでのタブ切り替え
        tab.addEventListener("keydown", function(event) {

            let nextIndex = index;

            if (event.key === "ArrowRight") {
                nextIndex = (index + 1) % tabs.length;

            } else if (event.key === "ArrowLeft") {
                nextIndex = (index - 1 + tabs.length) % tabs.length;

            } else if (event.key === "Home") {
                nextIndex = 0;

            } else if (event.key === "End") {
                nextIndex = tabs.length - 1;

            } else {
                return;
            }

            event.preventDefault();

            switchTab(tabs[nextIndex]);
            tabs[nextIndex].focus();
        });
    });

    // アレルギー注意文のリンクを押した場合
    const allergyLinks =
        document.querySelectorAll('a[href="#allergy-detail"]');

    allergyLinks.forEach(function(link) {

        link.addEventListener("click", function() {

            const allergyTab =
                document.getElementById("allergy-tab");

            if (allergyTab) {
                switchTab(allergyTab);
            }

        });
    });

    // 初期表示するタブ
    if (window.location.hash === "#allergy-detail") {

        switchTab(document.getElementById("allergy-tab"));

    } else {

        switchTab(tabs[0]);

    }

});