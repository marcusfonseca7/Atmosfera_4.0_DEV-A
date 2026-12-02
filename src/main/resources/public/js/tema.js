// Aplica ícones que dependem do tema (botão de tema e ícone dos dispositivos)
function aplicarIconesTema(isEscuro) {
    const theme_btn = document.getElementById("theme_btn");
    const theme_dispositivo = document.querySelectorAll(".device-icon");
    const sidebar_btn = document.getElementById("sidebar_btn");

    // Ícone de recolher: vermelho escuro no tema claro, branco no escuro
    if (sidebar_btn) sidebar_btn.src = isEscuro ? './img/sidebar/door.svg' : './img/sidebar/door-dark.svg';

    if (theme_btn) theme_btn.src = isEscuro ? './img/sidebar/moon.svg' : './img/sidebar/sun.svg';

    theme_dispositivo.forEach(icon => {
        icon.src = isEscuro ? './img/device-light.svg' : './img/device.svg';
    });
}

// Carregamento inicial da página
window.addEventListener('DOMContentLoaded', () => {
    const temaSalvo = localStorage.getItem('atmosfera_tema');
    const isEscuro = temaSalvo === 'escuro';
    const nomeTela = window.location.pathname.split("/").pop().split(".")[0]; // Obtém o nome da tela atual

    // 1. Aplica a classe de tema primeiro
    if (isEscuro) {
        document.body.classList.add('dark-mode');
    }

    aplicarIconesTema(isEscuro);

    if (nomeTela === "dashboard") {
        // 2. Inicializa os gráficos se estivermos na tela de dashboard
        inicializarGraficos();
    }
});

function alternarTema(initGraficos) {
    const isEscuro = document.body.classList.toggle('dark-mode');

    // 2. Salva preferência
    localStorage.setItem('atmosfera_tema', isEscuro ? 'escuro' : 'claro');

    // 3. Atualiza ícones (tema e dispositivos)
    aplicarIconesTema(isEscuro);

    // 4. Redesenha os gráficos com as cores do novo tema
    //    (inicializarGraficos já destrói as instâncias antigas do Chart.js)
    if (initGraficos == true && typeof inicializarGraficos === 'function') {
        inicializarGraficos();
        if (typeof carregarRegistros === 'function') carregarRegistros(); // repõe os dados reais
    }
}
