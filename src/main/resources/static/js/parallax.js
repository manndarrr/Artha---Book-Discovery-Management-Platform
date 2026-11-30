
/* ==========================================
   ARTHA — SHARED PAGE INITIALIZATION
========================================== */

// Reset scroll position only when returning to the homepage.
if (window.location.pathname === "/" && "scrollRestoration" in history) {
    history.scrollRestoration = "manual";

    window.addEventListener("pageshow", () => {
        window.scrollTo({
            top: 0,
            left: 0,
            behavior: "instant"
        });
    });
}

/* ==========================================
   ARTHA — UNIVERSAL PARALLAX ENGINE
   Shared by every application page
========================================== */

(() => {
    const background = document.querySelector(".parallax-background");

    if (!background) return;

    const image = new Image();
    image.src = "/images/artha.png";

    let imageHeight = 0;
    let ticking = false;

    const motionPreference = window.matchMedia(
        "(prefers-reduced-motion: reduce)"
    );

    function calculateDimensions() {
        if (!image.naturalWidth || !image.naturalHeight) return;

        const viewportWidth = window.innerWidth;
        const viewportHeight = window.innerHeight;

        const imageScale = viewportWidth / image.naturalWidth;

        imageHeight = Math.max(
            image.naturalHeight * imageScale,
            viewportHeight
        );

        background.style.height = `${imageHeight}px`;
        background.style.backgroundSize = "100% auto";
    }

    function updateParallax() {
        ticking = false;

        if (motionPreference.matches || !imageHeight) {
            background.style.transform = "translate3d(0, 0, 0)";
            return;
        }

        const pageHeight = document.documentElement.scrollHeight;
        const viewportHeight = window.innerHeight;

        const maximumScroll = Math.max(
            1,
            pageHeight - viewportHeight
        );

        const maximumBackgroundTravel = Math.max(
            0,
            imageHeight - viewportHeight
        );

        const progress = Math.min(
            1,
            Math.max(0, window.scrollY / maximumScroll)
        );

        const backgroundOffset =
            -progress * maximumBackgroundTravel;

        background.style.transform =
            `translate3d(0, ${backgroundOffset}px, 0)`;
    }

    function requestUpdate() {
        if (ticking) return;

        window.requestAnimationFrame(updateParallax);
        ticking = true;
    }

    function handleResize() {
        calculateDimensions();
        requestUpdate();
    }

    image.onload = handleResize;

    window.addEventListener("scroll", requestUpdate, {
        passive: true
    });

    window.addEventListener("resize", handleResize);

    const resizeObserver = new ResizeObserver(requestUpdate);
    resizeObserver.observe(document.body);

    motionPreference.addEventListener("change", requestUpdate);

    if (image.complete && image.naturalWidth) {
        handleResize();
    }
})();

/* ==========================================
   ARTHA — FEATURED BOOK CAROUSEL
========================================== */

(() => {
    const carousel = document.getElementById("featured-carousel");
    const previous = document.getElementById("books-previous");
    const next = document.getElementById("books-next");

    if (!carousel || !previous || !next) return;

    function getScrollDistance() {
        const card = carousel.querySelector(".featured-book");

        if (!card) return 280;

        const styles = window.getComputedStyle(carousel);
        const gap = parseFloat(styles.columnGap) || 0;

        return card.getBoundingClientRect().width + gap;
    }

    previous.addEventListener("click", () => {
        carousel.scrollBy({
            left: -getScrollDistance(),
            behavior: "smooth"
        });
    });

    next.addEventListener("click", () => {
        carousel.scrollBy({
            left: getScrollDistance(),
            behavior: "smooth"
        });
    });
})();
