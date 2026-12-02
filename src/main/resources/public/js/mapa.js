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

// Campos monitorados: se algum vier vazio no último registro, o tooltip indica a falha
const CAMPOS_MONITORADOS = [
    { chave: 'temperatura', nome: 'temperatura', rotulo: 'Temperatura', unidade: '°C' },
    { chave: 'umidade', nome: 'umidade', rotulo: 'Umidade', unidade: '%' },
    { chave: 'pressao', nome: 'pressão', rotulo: 'Pressão', unidade: 'hPa' },
    { chave: 'intensidadeWifi', nome: 'Wi-Fi', rotulo: 'Wi-Fi', unidade: 'dBm' }
];

function montarTooltip(id, registro) {
    // Sem nenhum registro: dispositivo offline
    if (!registro) {
        return `
            <p class="tt-titulo">Dispositivo ${id} <span class="tt-status">(Offline)</span></p>
            <p class="tt-info">Sem dados recentes</p>
        `;
    }

    const falhas = CAMPOS_MONITORADOS
        .filter(campo => registro[campo.chave] === null || registro[campo.chave] === undefined)
        .map(campo => campo.nome);

    if (falhas.length > 0) {
        return `
            <p class="tt-titulo">Dispositivo ${id} <span class="tt-status">(Ativo)</span></p>
            <p class="tt-erro">Falha no envio de dado de ${falhas.join(', ')}</p>
        `;
    }

    const leituras = CAMPOS_MONITORADOS
        .map(campo => `<p class="tt-info">${campo.rotulo}: ${registro[campo.chave]} ${campo.unidade}</p>`)
        .join('');

    return `
        <p class="tt-titulo">Dispositivo ${id} <span class="tt-status">(Ativo)</span></p>
        ${leituras}
    `;
}

async function carregarTooltip() {
    const tooltips = document.querySelectorAll(".dados-tooltip")

    if (!tooltips || tooltips.length === 0) {
        console.error("Tooltips não localizados");
        return;
    }

    try {
        const regDados = await carregarDados("registros")

        if (!regDados) return;

        tooltips.forEach(t => {
            const idPino = t.dataset.dispositivoId

            const regPino = regDados.filter(
                reg => String(reg.idDispositivoFk) === String(idPino)
            )

            // Registro mais recente do dispositivo (maior timeStamp)
            const regRecente = regPino.reduce(
                (maisNovo, reg) => (!maisNovo || reg.timeStamp > maisNovo.timeStamp) ? reg : maisNovo,
                null
            )

            t.innerHTML = montarTooltip(idPino, regRecente)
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