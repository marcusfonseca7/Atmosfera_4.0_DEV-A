package org.api.service.json.TrataDataIn;

public enum TypeObject {
    REGISTROS(
            "idDispositivoFk","time_stamp","temperatura", "umidade", "pressao",
                            "altitude", "luminosidade", "velocidadeVento", "direcaoVento",
                            "intensidadeWifi"

    ),
    DISPOSITIVOS("id_dispositivo", "nome", "latitude",
            "longitude", "tipo", "gatewayPaiFk");

    private final String[] atributos;

    TypeObject(String... atributos) {
        this.atributos = atributos;
    }

    public String[] getAtributos() {
        return atributos;
    }
}
