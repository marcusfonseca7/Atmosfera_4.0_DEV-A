// Carregamento inicial da página
window.addEventListener('DOMContentLoaded', () => {
    const temaSalvo = localStorage.getItem('atmosfera_tema');
    const isEscuro = temaSalvo === 'escuro';
    const nomeTela = window.location.pathname.split("/").pop().split(".")[0]; // Obtém o nome da tela atual

    // 1. Aplica a classe de tema primeiro
    if (isEscuro) {
        document.body.classList.add('dark-mode');
    }

    if(nomeTela === "dashboard") {
        // 2. Inicializa os gráficos se estivermos na tela de dashboard
        inicializarGraficos();
    }
});

function alternarTema(initGraficos) {
    const chartLinhas = document.getElementById('chartLinhas') || null;
    const chartWifi = document.getElementById('chartWifi') || null;
    const isEscuro = document.body.classList.toggle('dark-mode');
    const theme_btn = document.getElementById("theme_btn");
    const theme_dispositivo = document.querySelectorAll(".device-icon") || [];

    // 2. Salva preferência
    localStorage.setItem('atmosfera_tema', isEscuro ? 'escuro' : 'claro');

    // 3. Destrói os gráficos antigos antes de recriar com novas cores
    if (chartLinhas) chartLinhas.destroy();
    else console.warn("chartLinhas não está definido.");
    if (chartWifi) chartWifi.destroy();
    else console.warn("chartWifi não está definido.");

    if(initGraficos == true) {
        // 4. Redesenha os gráficos com as cores do novo tema
        inicializarGraficos();
    }

    if (isEscuro) {
        theme_btn.src = './img/sidebar/moon.svg';

        if(theme_dispositivo.length > 0) {
            theme_dispositivo.forEach(icon => {
                icon.src = './img/device-light.svg';
            });
        }
    }
    else {
        theme_btn.src = './img/sidebar/sun.svg';

        if(theme_dispositivo.length > 0) {
            theme_dispositivo.forEach(icon => {
                icon.src = './img/device.svg';
            });
        }
    }
}