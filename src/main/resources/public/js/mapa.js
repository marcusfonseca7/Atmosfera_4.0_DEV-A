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

        if (!Array.isArray(regDados) || !Array.isArray(dispDados)) return;

        tooltip.forEach(t => {
            const idPino = t.dataset.dispositivoId

            const disp = dispDados.find(
                d => String(d.idDispositivo) === String(idPino)
            )

            const regPino = regDados.filter(
                reg => String(reg.idDispositivoFk) === String(idPino)
            )

            if (regPino.length > 0) {
                const regRecente = regPino[regPino.length - 1]

                console.log(regRecente)

                t.innerHTML = `
                        <p><b>Nome:</b> ${disp.nome}</p>
                        <p><b>Temperatura:</b> ${regRecente.temperatura}</p>
                        <p><b>Umidade:</b> ${regRecente.umidade}</p>
                        <p><b>Pressão:</b> ${regRecente.pressao}</p>
                        <p><b>Altitude:</b> ${regRecente.altitude}</p>
                        <p><b>Luminosidade:</b> ${regRecente.luminosidade}</p>
                        <p><b>Velocidade do vento:</b> ${regRecente.velocidadeVento}</p>
                        <p><b>Direção do vento:</b> ${regRecente.direcaoVento}</p>
                        <p><b>Intensidade do Wifi:</b> ${regRecente.intensidadeWifi}</p>
                    `
            } else {
                console.warn("Sem dados recentes.")
                t.innerHTML = "Sem dados recentes..."
            }
        })
    } catch (error) {
        console.error("Erro ao requisitar dados: " + error)
    }
}

async function carregarDados(tabela) {
    switch (tabela) {
        case "registros":
            // TESTE USANDO OUTRA MÁQUINA
            let regDados = await fetch('http://10.83.138.31:8080/api/registros')
            // const regDados = await fetch("http://localhost:8080/api/registros")
            let respReg = await regDados.json()
            // console.log(respReg)
            return respReg;
            break;

        case "dispositivos":
            // TESTE USANDO OUTRA MÁQUINA
            let dispDados = await fetch('http://10.83.138.31:8080/api/dispositivos')
            // const dispDados = await fetch("http://localhost:8080/api/dispositivos")
            let respDisp = await dispDados.json()
            console.log(respDisp)
            return respDisp;
            break;

        default:
            console.error("Requisição não reconhecida.")
            return null;
            break;
    }
}

// ==========================================================================
// 3. INICIALIZAÇÃO AUTOMÁTICA
// ==========================================================================
async function atualizar() {
    await carregarTooltip()

    setTimeout(carregarTooltip, 3000)
}

window.addEventListener("load", atualizar)