// Carregamento inicial da página
window.addEventListener('DOMContentLoaded', () => {
    const temaSalvo = localStorage.getItem('atmosfera_tema');
    const isClaro = temaSalvo === 'claro';

    // 1. Aplica a classe de tema primeiro
    if (isClaro) {
        document.body.classList.add('light-mode');
    }

    // 3. Inicializa os gráficos com as cores corretas
    inicializarGraficos();
});

function alternarTema() {
    const isClaro = document.body.classList.toggle('light-mode');
    const theme_btn = document.getElementById("theme_btn");

    // 2. Salva preferência
    localStorage.setItem('atmosfera_tema', isClaro ? 'claro' : 'escuro');

    // 3. Destrói os gráficos antigos antes de recriar com novas cores
    if (chartLinhas) chartLinhas.destroy();
    if (chartWifi) chartWifi.destroy();

    // 4. Redesenha os gráficos com as cores do novo tema
    inicializarGraficos();

    if (isClaro) {
        theme_btn.src = './img/sidebar/moon.svg';
    }
    else {
        theme_btn.src = './img/sidebar/sun.svg';
    }
}