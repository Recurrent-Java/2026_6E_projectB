/* =====================================================================
   トップページのメインビジュアル
   ・5秒ごとに次の画像へふわっと切り替える
   ・画像の中央に、表示中の画像の1文（data-caption）を出す
   ・点を押すと、その画像に切り替える
   ===================================================================== */
document.addEventListener('DOMContentLoaded', () => {

    const hero = document.querySelector('.hero');
    if (!hero) {
        return;
    }

    const slides = Array.from(hero.querySelectorAll('.hero-slide'));
    const caption = hero.querySelector('.hero-caption');
    const dotsBox = hero.querySelector('.hero-dots');
    const INTERVAL = 5000; // 切り替えの間隔（ミリ秒）

    if (slides.length === 0) {
        return;
    }

    let current = slides.findIndex(s => s.classList.contains('is-active'));
    if (current < 0) {
        current = 0;
        slides[0].classList.add('is-active');
    }

    // 点（画像の数だけ作る）
    const dots = slides.map((slide, i) => {
        const dot = document.createElement('button');
        dot.type = 'button';
        dot.setAttribute('role', 'tab');
        dot.setAttribute('aria-label', `${i + 1}枚目の画像`);
        dot.setAttribute('aria-selected', i === current ? 'true' : 'false');
        dot.addEventListener('click', () => {
            show(i);
            restart();
        });
        dotsBox.appendChild(dot);
        return dot;
    });

    // 指定した番号の画像を表示する
    function show(index) {
        if (index === current) {
            return;
        }
        slides[current].classList.remove('is-active');
        dots[current].setAttribute('aria-selected', 'false');

        current = index;
        slides[current].classList.add('is-active');
        dots[current].setAttribute('aria-selected', 'true');

        // 1文は、いったん消してから入れ替える
        caption.classList.add('is-fading');
        setTimeout(() => {
            setCaption(slides[current].dataset.caption || '');
            caption.classList.remove('is-fading');
        }, 500);
    }

    // 1文を「、」の後ろで区切って入れる（狭い画面で「、」のところで改行されるように）
    function setCaption(text) {
        caption.textContent = '';
        text.split(/(?<=、)/).forEach(part => {
            const span = document.createElement('span');
            span.textContent = part;
            caption.appendChild(span);
        });
    }

    // 自動で切り替える（画像が1枚だけなら切り替えない）
    let timer = null;
    function restart() {
        if (timer) {
            clearInterval(timer);
        }
        if (slides.length > 1) {
            timer = setInterval(() => show((current + 1) % slides.length), INTERVAL);
        }
    }
    restart();

    // 別のタブを見ている間は止める
    document.addEventListener('visibilitychange', () => {
        if (document.hidden) {
            clearInterval(timer);
            timer = null;
        } else {
            restart();
        }
    });
});