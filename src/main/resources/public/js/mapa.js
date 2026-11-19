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

function carregarTooltip() {
    const infoTooltip = document.querySelectorAll("#dados-")

    if(!infoTooltip || infoTooltip.length === 0) {
        console.error("Tooltips não localizados");
        return;
    }

    fetch("http://localhost:8080/api/registros")
        .then(res => res.json())
        .then(data => {
            if(!data || data.length === 0) return;

            const dados = data.

            
        })
        .catch(err => console.error("Erro ao requisitar registros: ", err))
}

// ==========================================================================
// 3. INICIALIZAÇÃO AUTOMÁTICA
// ==========================================================================
window.onload = () => {
    carregarTooltip();

    // Atualiza a cada 3 segundos em tempo real
    setInterval(carregarTooltip, 3000);
};