package org.api.entity;

public class Dispositivo {
    private int idDispositivo;
    private String nomeDispositivo;
    private String localizacao;
    private String tipoDispositivo;
    private Integer gatewayPaiFk;

    public Dispositivo(int idDispositivo, String nomeDispositivo, String localizacao, String tipoDispositivo, int gatewayPaiFk) {
        this.idDispositivo = idDispositivo;
        this.nomeDispositivo = nomeDispositivo;
        this.localizacao = localizacao;
        this.tipoDispositivo = tipoDispositivo;
        this.gatewayPaiFk = gatewayPaiFk;
    }

    public String toString(){
        return String.format(
                "%d %s %s %s %d",
                idDispositivo, nomeDispositivo, localizacao, tipoDispositivo, gatewayPaiFk
        );
    }

    public Dispositivo() {}

    public int getIdDispotivo() {
        return idDispositivo;
    }

    public void setIdDispotivo(int idDispotivo) {
        this.idDispositivo = idDispotivo;
    }

    public String getNomeDispositivo() {
        return nomeDispositivo;
    }

    public void setNomeDispositivo(String nomeDispositivo) {
        this.nomeDispositivo = nomeDispositivo;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }

    public String getTipoDispositivo() {
        return tipoDispositivo;
    }

    public void setTipoDispositivo(String tipoDispositivo) {
        this.tipoDispositivo = tipoDispositivo;
    }

    public int getGatewayPaiFk() {
        return gatewayPaiFk;
    }

    public void setGatewayPaiFk(Integer gatewayPaiFk) {
        this.gatewayPaiFk = gatewayPaiFk;
    }
}