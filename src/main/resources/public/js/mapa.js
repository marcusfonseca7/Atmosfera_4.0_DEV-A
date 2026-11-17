const pins = document.querySelectorAll('.dispPin');

pins.forEach((pin) => {
    const tooltip = pin.querySelector('.tooltip');
    let hideTimeout;

    pin.addEventListener('mouseenter', () => {
        clearTimeout(hideTimeout)

        tooltip.classList.remove("off")

        // Força o navegador a renderizar o estado inicial (opacity: 0)
        void tooltip.offsetHeight

        tooltip.classList.add("on")
    });

    pin.addEventListener('mouseleave', () => {
        tooltip.classList.remove("on")

        hideTimeout = setTimeout(() => {
            tooltip.classList.add("off")
        }, 300)
    });
});