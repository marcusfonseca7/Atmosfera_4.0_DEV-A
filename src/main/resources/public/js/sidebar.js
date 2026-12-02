const sidebar = document.getElementById("sidebar");

if (sidebar) {
    const screenName = window.location.pathname.split("/").pop().split(".")[0]; // Obtém o nome da tela atual
    let initGraficos = false; // Inicializa a variável initGraficos como false

    if (screenName === "dashboard") initGraficos = true; // Se a tela for dashboard, define initGraficos como true

    sidebar.innerHTML = `
        <div class="sidebar-header">
            <a href="./dashboard.html">
                <h1>Atmosfera 4.0</h1>
            </a>
            <img src="./img/sidebar/door-dark.svg" alt="Recolher menu" id="sidebar_btn">
        </div>

        <div class="line"></div>

        <div class="sidebar-body">
        
            <a href="./dashboard.html" class="sidebar-item" data-page="dashboard">
                <img src="./img/sidebar/home.svg" alt="Dashboard">
                <p>Dashboard</p>
            </a>

            <!-- DEVICES -->
            <a href="./dispositivos.html" class="sidebar-item" data-page="dispositivos">
                <img src="./img/sidebar/device.svg" alt="Dispositivos">
                <p>Dispositivos</p>
            </a>

            <a href="./mapa.html" class="sidebar-item" data-page="mapa">
                <img src="./img/sidebar/location.svg" alt="Mapa">
                <p>Mapa</p>
            </a>

            <a href="./simulador.html" class="sidebar-item" data-page="simulador">
                <img src="./img/sidebar/simulation.svg" alt="Simulador">
                <p>Simulador</p>
            </a>

            <a href="./relatorios.html" class="sidebar-item" data-page="relatorios">
                <img src="./img/sidebar/report.svg" alt="Relatório">
                <p>Relatórios</p>
            </a>
        </div>

        <div class="line"></div>
        
        <div class="sidebar-footer">
            <a href="#" class="footer-item" data-page="perfil">
                <img src="./img/sidebar/profile.svg" alt="Perfil">
                <p>Perfil</p>
            </a>
        </div>

        <div class="sidebar-spacer"></div>

        <div class="line"></div>

        <img src="./img/sidebar/sun.svg" alt="Alternar tema" class="theme-btn" onclick="alternarTema(${initGraficos})" id="theme_btn">
    `

    // Destaca o item da página atual
    const itemAtivo = sidebar.querySelector(`[data-page="${screenName}"]`);
    if (itemAtivo) itemAtivo.classList.add("active");

    const sidebar_btn = document.getElementById("sidebar_btn");
    const sections = document.getElementsByTagName("section");

    sidebar_btn.addEventListener("click", () => {
        sidebar.classList.toggle("closed");

        for (let i = 0; i < sections.length; i++) {
            sections[i].classList.toggle("opened");
        }
    });
} else {
    console.warn("Não foi possível encontrar o campo 'sidebar'.")
}