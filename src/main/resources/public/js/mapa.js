const pins = document.querySelectorAll('.dispPin');

pins.forEach((pin) => {
    const tooltip = pin.querySelector('.tooltip');

    pin.addEventListener('mouseenter', () => {
        tooltip.classList.remove('off');
    });

    pin.addEventListener('mouseleave', () => {
        tooltip.classList.add('off');
    });
});