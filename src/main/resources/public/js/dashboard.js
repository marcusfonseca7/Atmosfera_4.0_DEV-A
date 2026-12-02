let chartLinhas = null;
let chartWifi = null;

// Valores de exemplo exibidos até a API responder (mesmos valores do layout de referência)
const AMOSTRA = {
    tempos: ['', '', '', '', '', '', '', '', '', '', '', ''],
    umidade: [0.45, 0.52, 0.78, 1.1, 1.45, 1.68, 1.82, 1.79, 1.55, 1.2, 0.9, 0.63],
    temperatura: [0.97, 0.99, 1.07, 1.15, 1.28, 1.4, 1.52, 1.52, 1.45, 1.3, 1.12, 1.01],
    wifiDbm: -55
};

// ==========================================================================
// PLUGIN: desenha o gauge Wi-Fi (degradê, pontas arredondadas e textos)
// ==========================================================================
const wifiGaugePlugin = {
    id: 'wifiGauge',

    // Valores padrão: usados se a opção não for informada em options.plugins.wifiGauge
    defaults: {
        trackColor: '#c5ccd9',
        textColor: '#4a4a55',
        colorStart: '#ffb074',
        colorEnd: '#ff2a1f'
    },

    beforeDatasetsDraw(chart, args, opts) {
        const { ctx } = chart;
        const arc = chart.getDatasetMeta(0).data[0];
        if (!arc) return;

        const cx = arc.x, cy = arc.y;
        const outer = arc.outerRadius, inner = arc.innerRadius;
        const lw = outer - inner;          // espessura do arco
        const r = (outer + inner) / 2;     // raio da linha central
        const cap = (lw / 2) / r;          // ângulo ocupado pela ponta arredondada

        const pct = chart.data.datasets[0].data[0] / 100;
        const startAngle = Math.PI + cap;
        const endAngle = 2 * Math.PI - cap;
        const valueAngle = startAngle + (endAngle - startAngle) * pct;

        ctx.save();
        ctx.lineWidth = lw;
        ctx.lineCap = 'round';

        // Trilho cinza (fundo)
        ctx.beginPath();
        ctx.arc(cx, cy, r, startAngle, endAngle);
        ctx.strokeStyle = opts.trackColor;
        ctx.stroke();

        // Arco de valor com degradê vertical (laranja embaixo → vermelho em cima)
        if (pct > 0) {
            const grad = ctx.createLinearGradient(0, cy, 0, cy - outer);
            grad.addColorStop(0, opts.colorStart);
            grad.addColorStop(0.75, opts.colorEnd);
            grad.addColorStop(1, opts.colorEnd);

            ctx.beginPath();
            ctx.arc(cx, cy, r, startAngle, valueAngle);
            ctx.strokeStyle = grad;
            ctx.stroke();
        }

        // Textos
        const fontFamily = getComputedStyle(document.body).fontFamily;
        const dbm = chart.wifiDbm;
        ctx.fillStyle = opts.textColor;
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';

        ctx.font = `700 ${outer * 0.42}px ${fontFamily}`;
        ctx.fillText(dbm !== null && dbm !== undefined ? dbm : '--', cx, cy - outer * 0.1);

        ctx.font = `600 ${outer * 0.14}px ${fontFamily}`;
        ctx.fillText('dBm', cx, cy + outer * 0.26);

        ctx.font = `600 ${outer * 0.17}px ${fontFamily}`;
        ctx.fillText(classificarWifi(dbm), cx, cy + outer * 0.72);

        ctx.restore();
    }
};

function classificarWifi(dbm) {
    if (dbm === null || dbm === undefined) return '--';
    if (dbm >= -60) return 'Excelente';
    if (dbm >= -70) return 'Bom';
    if (dbm >= -80) return 'Regular';
    return 'Fraco';
}

// ==========================================================================
// 1. INICIALIZAÇÃO DOS GRÁFICOS (Chart.js)
// ==========================================================================
function inicializarGraficos() {
    if (chartLinhas) {
        chartLinhas.destroy();
        chartLinhas = null;
    }
    if (chartWifi) {
        chartWifi.destroy();
        chartWifi = null;
    }

    // Obtém os estilos computados do <body> (lê o tema dark ou light-mode)
    const bodyStyle = getComputedStyle(document.body);

    // 2. Leitura das variáveis CSS
    const colorTemp = bodyStyle.getPropertyValue('--chart-temp-color').trim();
    const colorTempEnd = bodyStyle.getPropertyValue('--chart-temp-color-end').trim() || colorTemp;
    const colorUmid = bodyStyle.getPropertyValue('--chart-umid-color').trim();
    const colorGrid = bodyStyle.getPropertyValue('--chart-grid').trim();
    const colorTick = bodyStyle.getPropertyValue('--chart-tick').trim();
    const colorTextMain = bodyStyle.getPropertyValue('--text-main').trim();
    const colorWifiBg = bodyStyle.getPropertyValue('--wifi-bg-color').trim();
    const colorWifiText = bodyStyle.getPropertyValue('--text-header').trim();
    const colorLegend = bodyStyle.getPropertyValue('--title-graphic').trim() || colorTextMain;

    // Linha de temperatura: degradê horizontal (laranja → vermelho no tema escuro)
    const temperaturaGradiente = (context) => {
        const { chart } = context;
        const { ctx, chartArea } = chart;
        if (!chartArea) return colorTemp;
        const grad = ctx.createLinearGradient(chartArea.left, 0, chartArea.right, 0);
        grad.addColorStop(0, colorTemp);
        grad.addColorStop(1, colorTempEnd);
        return grad;
    };

    // --- Gráfico de Linhas (Temperatura e Umidade) ---
    const ctxLinhas = document.getElementById('chartLinhas');
    if (ctxLinhas) {
        chartLinhas = new Chart(ctxLinhas.getContext('2d'), {
            type: 'line',
            data: {
                labels: AMOSTRA.tempos, // Horários das leituras
                datasets: [
                    {
                        label: 'Umidade',
                        data: AMOSTRA.umidade,
                        borderColor: colorUmid,
                        backgroundColor: colorUmid,
                        borderWidth: 4,
                        pointRadius: 0,
                        pointHoverRadius: 5,
                        tension: 0.35,
                        fill: false
                    },
                    {
                        label: 'Temperatura',
                        data: AMOSTRA.temperatura,
                        borderColor: temperaturaGradiente,
                        backgroundColor: colorTemp,
                        borderWidth: 4,
                        pointRadius: 0,
                        pointHoverRadius: 5,
                        tension: 0.35,
                        fill: false
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                interaction: { mode: 'index', intersect: false },
                scales: {
                    x: {
                        ticks: { display: false },
                        grid: { display: false },
                        border: { color: colorGrid }
                    },
                    y: {
                        beginAtZero: true,
                        ticks: { color: colorTick, padding: 12, maxTicksLimit: 5 },
                        grid: { color: colorGrid, lineWidth: 1 },
                        border: { display: false }
                    }
                },
                plugins: {
                    legend: {
                        position: 'top',
                        align: 'center',
                        labels: {
                            color: colorLegend,
                            usePointStyle: true,
                            pointStyle: 'circle',
                            boxWidth: 8,
                            boxHeight: 8,
                            padding: 22
                        }
                    }
                }
            }
        });
    }

    // --- Medidor Semicircular (Gauge) para Wi-Fi ---
    const ctxWifi = document.getElementById('chartWifi');
    if (ctxWifi) {
        chartWifi = new Chart(ctxWifi.getContext('2d'), {
            type: 'doughnut',
            data: {
                labels: ['Sinal', 'Restante'],
                datasets: [{
                    data: [70, 30],
                    backgroundColor: ['transparent', 'transparent'], // o plugin desenha
                    borderWidth: 0
                }]
            },
            options: {
                rotation: -90,
                circumference: 180,
                cutout: '78%',
                responsive: true,
                maintainAspectRatio: false,
                layout: { padding: { top: 10, left: 10, right: 10, bottom: 75 } },
                plugins: {
                    tooltip: { enabled: false },
                    legend: { display: false },
                    // CORREÇÃO: as opções do plugin ficam aqui dentro de "plugins"
                    wifiGauge: {
                        trackColor: colorWifiBg || '#c5ccd9',
                        textColor: colorWifiText || '#4a4a55',
                        colorStart: '#ffb074',
                        colorEnd: '#ff2a1f'
                    }
                }
            },
            plugins: [wifiGaugePlugin]
        });
        chartWifi.wifiDbm = AMOSTRA.wifiDbm;
    }
}

// ==========================================================================
// 2. BUSCA DE DADOS NA API JAVA E ATUALIZAÇÃO DA TELA
// ==========================================================================
function carregarRegistros() {
    // TESTE USANDO OUTRA MÁQUINA
    fetch('http://10.83.139.33:8080/api/registros')
        // fetch('http://localhost:8080/api/registros')
        .then(res => res.json())
        .then(data => {
            if (!data || data.length === 0) return;

            // --- A. Atualiza Cards Superiores (Última Leitura do MySQL) ---
            const ultimo = data[0];

            const lblTemp = document.getElementById('lblTemp');
            if (lblTemp) lblTemp.innerText = `${ultimo.temperatura} °C`;

            const lblUmid = document.getElementById('lblUmid');
            if (lblUmid) lblUmid.innerText = `${ultimo.umidade}%`;

            const lblPressao = document.getElementById('lblPressao');
            if (lblPressao) lblPressao.innerText = `${ultimo.pressao} hPa`;

            // --- B. Preenche a Tabela de Logs (LIMITADO AOS 7 ÚLTIMOS REGISTROS) ---
            const tabela = document.getElementById('tabelaRegistros');
            if (tabela) {
                tabela.innerHTML = '';

                // O .slice(0, 7) filtra apenas os 7 primeiros/mais recentes itens
                data.slice(0, 7).forEach(reg => {
                    const linha = document.createElement('div');
                    linha.className = 'line';

                    const dataHora = new Date(reg.timeStamp).toLocaleString('pt-BR', {
                        timeZone: 'America/Sao_Paulo',
                        day: '2-digit', month: '2-digit', year: 'numeric',
                        hour: '2-digit', minute: '2-digit', hour12: false
                    }).replace(',', '');

                    linha.innerHTML = `
                        <p class="cell">${reg.idRegistro}</p>
                        <p class="cell">${reg.idDispositivoFk}</p>
                        <p class="cell">${dataHora}</p>
                        <p class="cell">${reg.temperatura} °C</p>
                        <p class="cell">${reg.umidade}%</p>
                        <p class="cell">${reg.pressao} hPa</p>
                        <p class="cell">${reg.intensidadeWifi} dBm</p>
                    `;
                    tabela.appendChild(linha);
                });
            }

            // --- C. Atualiza Gráfico de Linhas (Últimos 10 registros do mais antigo para o mais recente) ---
            const registrosOrdenados = [...data].reverse();
            const tempos = [];
            const temps = [];
            const umids = [];

            registrosOrdenados.slice(-10).forEach(reg => {
                tempos.push(new Date(reg.timeStamp).toLocaleTimeString('sv-SE', {timeZone: 'America/Sao_Paulo'}));
                temps.push(reg.temperatura);
                umids.push(reg.umidade);
            });

            if (chartLinhas) {
                chartLinhas.data.labels = tempos;
                chartLinhas.data.datasets[0].data = umids;   // Umidade
                chartLinhas.data.datasets[1].data = temps;   // Temperatura
                chartLinhas.update();
            }

            // --- D. Atualiza Medidor Wi-Fi ---
            if (ultimo && chartWifi) {
                const wifiDbm = ultimo.intensidadeWifi;
                // Converte dBm (-100 a -30) para % (0 a 100)
                const wifiPorcentagem = Math.min(Math.max(Math.round((wifiDbm + 100) * 1.55), 0), 100);

                chartWifi.wifiDbm = wifiDbm; // usado pelo plugin nos textos
                chartWifi.data.datasets[0].data = [wifiPorcentagem, 100 - wifiPorcentagem];
                chartWifi.update();
            }
        })
        .catch(err => console.error("Erro ao carregar dados da API:", err));
}

// ==========================================================================
// 3. INICIALIZAÇÃO AUTOMÁTICA
// ==========================================================================
window.onload = () => {
    inicializarGraficos();
    carregarRegistros();
    // Atualiza a cada 60 segundos em tempo real
    setInterval(carregarRegistros, 60000);
};