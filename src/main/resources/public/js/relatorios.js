function baixarRelatorio(formato) {
    const periodo = document.getElementById("periodo").value;

    const url = "/api/relatorios/" + formato
        + "?periodo=" + encodeURIComponent(periodo);

    window.location.href = url;
}