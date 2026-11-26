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

async function carregarTooltip() {
    const tooltip = document.querySelectorAll(".dados-tooltip")

    if (!tooltip || tooltip.length === 0) {
        console.error("Tooltips não localizados");
        return;
    }

    try {
        const [regDados, dispDados] = await Promise.all([
            carregarDados("registros"),
            carregarDados("dispositivos")
        ])

        if(!regDados || !dispDados) return;

        tooltip.forEach(t => {
            const idPino = t.dataset.dispositivoId

            const disp = dispDados.find(
                d => String(d.id_dispositivo) === String(idPino)
            )

            const regPino = regDados.filter(
                reg => String(reg.idDispositivoFk) === String(idPino)
            )

            if (regPino.length > 0) {
                const regRecente = regPino[regPino.length - 1]

                t.innerHTML = `
                        <p>Nome: ${disp.nome_dispositivo}</p>
                        <p>Temperatura: ${regPino.temperatura}</p>
                        <p>Umidade: ${regPino.umidade}</p>
                        <p>Pressão: ${regPino.pressao}</p>
                        <p>Altitude: ${regPino.altitude}</p>
                        <p>Luminosidade: ${regPino.luminosidade}</p>
                        <p>Velocidade do vento: ${regPino.velocidadeVento}</p>
                        <p>Direção do vento: ${regPino.direcaoVento}</p>
                        <p>Intensidade do Wifi: ${regPino.intensidadeWifi}</p>
                    `
            } else {
                console.warn("Sem dados recentes.")
                tooltip.innerHTML = "Sem dados recentes..."
            }
        })  
    } catch (error) {
        console.error("Erro ao requisitar dados: " + error)
    }
}

async function carregarDados(tabela) {
    if (tabela == "registros") {
        // TESTE USANDO OUTRA MÁQUINA
        // const regDados = await fetch('http://10.83.139.33:8080/api/registros')
         const regDados = await fetch("http://localhost:8080/api/registros")
        const respDados = await regDados.json()
        return respDados;
    } else if (tabela == "dispositivos") {
        const dispDados = await fetch("http://localhost:8080/api/dispositivo")
        const respDados = await dispDados.json()
        return respDados;
    } else {
        console.error("Requisição não reconhecida.")
        return null;
    }
}

// ==========================================================================
// 3. INICIALIZAÇÃO AUTOMÁTICA
// ==========================================================================
window.onload = () => {
    carregarTooltip();

    // Atualiza a cada 3 segundos em tempo real
    setInterval(carregarTooltip, 3000);
};