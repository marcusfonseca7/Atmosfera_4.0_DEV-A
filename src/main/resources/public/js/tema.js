// Função auxiliar para atualizar a logo e o texto do botão
function atualizarElementosTema(isClaro) {
    const btnTema = document.getElementById('btnTema');
    const logoImg = document.querySelector('.logo-container img');

    if (btnTema) {
        btnTema.innerText = isClaro ? '☀️ Modo Claro' : '🌙 Modo Escuro';
    }

    if (logoImg) {
        logoImg.src = isClaro ? 'img/senai_logo.png' : 'img/logos_senai_branco.png';
    }
}

function alternarTema() {
    const isClaro = document.body.classList.toggle('light-mode');
    
    // 1. Atualiza logo e botão
    atualizarElementosTema(isClaro);

    // 2. Salva preferência
    localStorage.setItem('atmosfera_tema', isClaro ? 'claro' : 'escuro');

    // 3. Destrói os gráficos antigos antes de recriar com novas cores
    if (chartLinhas) chartLinhas.destroy();
    if (chartWifi) chartWifi.destroy();

    // 4. Redesenha os gráficos com as cores do novo tema
    inicializarGraficos();
}

// Carregamento inicial da página
window.addEventListener('DOMContentLoaded', () => {
    const temaSalvo = localStorage.getItem('atmosfera_tema');
    const isClaro = temaSalvo === 'claro';

    // 1. Aplica a classe de tema primeiro
    if (isClaro) {
        document.body.classList.add('light-mode');
    }

    // 2. Atualiza logo e botão
    atualizarElementosTema(isClaro);

    // 3. Inicializa os gráficos com as cores corretas
    inicializarGraficos();
});