const header = document.getElementById("header")

if (header) {
    const screenName = window.location.pathname.split("/").pop().split(".")[0]; // Obtém o nome da tela atual
    let headerTitle;

    switch (screenName) {
        case "dashboard":
            headerTitle = "Dashboard";
            break;

        case "dispositivos":
            headerTitle = "Dispositivos";
            break;

        case "mapa":
            headerTitle = "Planta de Conectividade";
            break;

        case "relatorios":
            headerTitle = "Relatórios";
            break;

        case "simulador":
            headerTitle = "Simulador";
            break;

        default:
            headerTitle = "Página não identificada"
            break;
    }

    header.innerHTML = `
        <p>${headerTitle}</p>
        <img src="./img/senai.svg" alt="logo_senai">
    `
} else {
    console.warn("Não foi possível encontrar o campo 'header'.")
}