/// FUNÇÃO APENAS PARA TESTE E EXIBIÇÃO
function definirCores() {
    const allCards = document.querySelectorAll(".card");

    allCards.forEach(card => {
        const statusEl = card.querySelector(".statusDisp");

        if (!statusEl) return;

        const valorStatus = statusEl.textContent.trim();

        card.classList.remove("ativo", "falha", "offline");

        if (valorStatus === "Ativo") {
            card.classList.add("ativo");
        } else if (valorStatus === "Falha") {
            card.classList.add("falha");
        } else {
            card.classList.add("offline");
        }
    });
}

definirCores();