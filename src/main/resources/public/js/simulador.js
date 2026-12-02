let intervaloSimulacao = null;

function gerarValorAleatorio(min, max, decimais = 1) {
    const valor = Math.random() * (max - min) + min;
    return parseFloat(valor.toFixed(decimais));
}

function enviarLeitura() {
    // 1. Captura os valores configurados na tela
    const idDispositivo = parseInt(document.getElementById('dispositivoId').value) || 1;
    const dataAtual = Math.floor(Date.now() / 1000) // Pega o timeStamp atual em segundos

    const tempMin = parseFloat(document.getElementById('tempMin').value) || 18;
    const tempMax = parseFloat(document.getElementById('tempMax').value) || 32;
    const umidMin = parseFloat(document.getElementById('umidMin').value) || 40;
    const umidMax = parseFloat(document.getElementById('umidMax').value) || 85;

    // 2. Gera os dados simulados de todos os sensores do Atmosfera 4.0
    const temperatura = gerarValorAleatorio(tempMin, tempMax, 1);
    const umidade = gerarValorAleatorio(umidMin, umidMax, 1);
    const pressao = gerarValorAleatorio(1005.0, 1020.0, 1);
    const altitude = 770.0; // Valor fixo ou simulado
    const luminosidade = gerarValorAleatorio(200.0, 900.0, 1);
    const velocidadeVento = gerarValorAleatorio(0.0, 25.0, 1);
    const direcaoVento = Math.floor(gerarValorAleatorio(0, 360, 0));
    const intensidadeWifi = Math.floor(gerarValorAleatorio(-90, -40, 0));

    // 3. Monta o payload JSON completo para o Java
    const payload = {
        "time_stamp": dataAtual,
        "temperatura": temperatura,
        "umidade": umidade,
        "pressao": pressao,
        "altitude": altitude,
        "luminosidade": luminosidade,
        "velocidadeVento": velocidadeVento,
        "direcaoVento": direcaoVento,
        "intensidadeWifi": intensidadeWifi,
        "idDispositivoFk": idDispositivo
    };

    // 4. Envia o POST para a API Java (`/api/registros`)
    // TESTE COM OUTRA MÁQUINA
    fetch('http://10.83.138.31:8080/api/registros', {
    // fetch('http://localhost:8080/api/registros', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    })
    .then(res => {
        if (!res.ok) throw new Error("Erro ao gravar registro");
        return res.json();
    })
    .then(data => {
        // 5. Atualiza a tela com o registro enviado
        const agora = new Date();
        document.getElementById('lblData').innerText = agora.toLocaleDateString('pt-BR');
        document.getElementById('lblHora').innerText = agora.toLocaleTimeString('pt-BR');

        document.getElementById('lblTemp').innerText = `${temperatura} °C`;
        document.getElementById('lblUmid').innerText = `${umidade} %`;
        document.getElementById('lblPressao').innerText = `${pressao} hPa`;
        document.getElementById('lblWifi').innerText = `${intensidadeWifi} dBm`;
    })
    .catch(err => console.error("Erro na simulação:", err));
}

function iniciarSimulacao() {
    const frequenciaSegundos = parseInt(document.getElementById('frequencia').value) || 5;

    // Desabilita o botão Iniciar e habilita o botão Parar
    document.getElementById('btnIniciar').disabled = true;
    document.getElementById('btnParar').disabled = false;

    // Executa a primeira vez de imediato
    enviarLeitura();

    // Inicia o envio periódico
    intervaloSimulacao = setInterval(enviarLeitura, frequenciaSegundos * 1000);
}

function pararSimulacao() {
    if (intervaloSimulacao) {
        clearInterval(intervaloSimulacao);
        intervaloSimulacao = null;
    }

    // Reverte o estado dos botões
    document.getElementById('btnIniciar').disabled = false;
    document.getElementById('btnParar').disabled = true;
}