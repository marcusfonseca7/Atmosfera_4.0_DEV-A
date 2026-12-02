function baixarRelatorio(formato) {
    const periodo = document.getElementById("periodo").value;

    // TESTE COM OUTRA MÁQUINA
    const url = "http://10.83.138.31:8080/api/relatorios/" + formato + "?periodo=" + encodeURIComponent(periodo);

    // const url = "http://localhost:8080/api/relatorios/" + formato + "?periodo=" + encodeURIComponent(periodo);

    window.location.href = url;
}