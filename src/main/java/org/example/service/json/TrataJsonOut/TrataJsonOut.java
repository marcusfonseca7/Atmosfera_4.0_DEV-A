package org.example.service.json.TrataJsonOut;

import org.example.entity.Dispositivo;
import org.example.entity.Registro;
import org.example.service.json.TrataDataIn.TrataDataIn;

import java.sql.Timestamp;
import java.util.List;

import static org.example.service.json.TrataDataIn.JsonSimples.extrairInt;
import static org.example.service.json.TrataDataIn.JsonSimples.extrairString;

public class TrataJsonOut{
    private static TrataDataIn trataDataIn = new  TrataDataIn();

    public static Registro extrairRegistroJson(String json) {

        Registro r = new Registro();


        r.setIdDispositivoFk(trataDataIn.extractDisp(
                json, "idDispositivoFk", 1));

        int intTemp = Integer.parseInt(extrairString(json, "time_stamp", ""));

        r.setTimeStamp(new Timestamp(intTemp));

        r.setTemperatura(trataDataIn.extracFloat(
                json, "temperatura"));

        r.setUmidade(trataDataIn.extracFloat(
                json, "umidade"));

        r.setPressao(trataDataIn.extracFloat(
                json, "pressao"));

        r.setAltitude(trataDataIn.extracFloat(
                json, "altitude"));

        r.setLuminosidade(trataDataIn.extracFloat(
                json, "luminosidade"));

        r.setVelocidadeVento(trataDataIn.extracFloat(
                json, "velocidadeVento"));

        r.setDirecaoVento(trataDataIn.extractInt(
                json, "direcaoVento"));

        r.setIntensidadeWifi(trataDataIn.extractInt(
                json, "intensidadeWifi"));

        return r;
    }

    // Converte a lista de registros para JSON
    public static String converterListaParaJson(
            List<Registro> lista) {

        StringBuilder sb = new StringBuilder("[");

        for (int i = 0; i < lista.size(); i++) {

            Registro r = lista.get(i);

            sb.append("{")
                    .append("\"idRegistro\":")
                    .append(r.getIdRegistro()).append(",")

                    .append("\"idDispositivoFk\":")
                    .append(r.getIdDispositivoFk()).append(",")

                    .append("\"temperatura\":")
                    .append(r.getTemperatura()).append(",")

                    .append("\"umidade\":")
                    .append(r.getUmidade()).append(",")

                    .append("\"pressao\":")
                    .append(r.getPressao()).append(",")

                    .append("\"intensidadeWifi\":")
                    .append(r.getIntensidadeWifi()).append(",")

                    .append("\"timeStamp\":")
                    .append(r.getTimeStamp() != null
                            ? r.getTimeStamp().getTime()
                            : System.currentTimeMillis())

                    .append("}");

            if (i < lista.size() - 1) {
                sb.append(",");
            }
        }

        sb.append("]");
        return sb.toString();
    }

    public static Dispositivo extrairDispJson(String json) {

        Dispositivo d = new Dispositivo();

        d.setIdDispotivo(extrairInt(
                json, "id_dispositivo", 1));

        d.setNomeDispositivo(extrairString(json, "nome", ""));

        d.setLocalizacao(extrairString(json, "localizacao", ""));

        d.setTipoDispositivo(extrairString(json, "tipo", ""));

        d.setGatewayPaiFk(extrairInt(json, "gatewayPaiFk", 1));
        return d;
    }

}
