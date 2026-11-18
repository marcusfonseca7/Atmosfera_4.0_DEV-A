function baixarRelatorio(formato) {
    const periodo = document.getElementById("periodo").value;

    const url = "http://localhost:8080/api/relatorios/" + formato
        + "?periodo=" + encodeURIComponent(periodo);

    window.location.href = url;
}