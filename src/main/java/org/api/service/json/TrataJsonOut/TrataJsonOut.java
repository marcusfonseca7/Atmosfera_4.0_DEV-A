package org.api.service.json.TrataJsonOut;

import org.api.entity.Dispositivo;
import org.api.entity.Registro;
import org.api.service.json.TrataDataIn.ExtracJson;
import org.api.service.json.TrataDataIn.TrataDataIn;
import org.api.service.json.TrataDataIn.TypeObject;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import static org.api.service.json.TrataDataIn.JsonSimples.extrairString;

public class TrataJsonOut{
    private static final TrataDataIn trataDataIn = new  TrataDataIn();

    public static Registro extrairRegistroJson(String json) {

        if (!ExtracJson.checks(json, TypeObject.REGISTROS)){
            throw new IllegalArgumentException("Os parametros do json não estão no formato esperado.");
        }

        Registro r = new Registro();

        r.setIdDispositivoFk(trataDataIn.extractDisp(json, "idDispositivoFk"));

        Integer intTemp = trataDataIn.extractInt(json, "time_stamp");

        System.out.println(intTemp);

        System.out.println(new Timestamp(intTemp));

        r.setTimeStamp(intTemp == null ? Timestamp.from(Instant.now()) : Timestamp.from(Instant.ofEpochSecond(Integer.toUnsignedLong(intTemp))));
        r.setTemperatura(trataDataIn.extracFloat(json, "temperatura"));
        r.setUmidade(trataDataIn.extracFloat(json, "umidade"));
        r.setPressao(trataDataIn.extracFloat(json, "pressao"));
        r.setAltitude(trataDataIn.extracFloat(json, "altitude"));
        r.setLuminosidade(trataDataIn.extracFloat(json, "luminosidade"));
        r.setVelocidadeVento(trataDataIn.extracFloat(json, "velocidadeVento"));
        r.setDirecaoVento(trataDataIn.extractInt(json, "direcaoVento"));
        r.setIntensidadeWifi(trataDataIn.extractInt(json, "intensidadeWifi"));

        return r;
    }

    // Converte a lista de registros para JSON
    public static String registroConvertToListJson(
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

    public static String dispositivoConvertToListJson(
            List<Dispositivo> lista) {

        StringBuilder sb = new StringBuilder("[");

        for (int i = 0; i < lista.size(); i++) {

            Dispositivo r = lista.get(i);

            sb.append("{")
                    .append("\"idDispositivo\": ")
                    .append(r.getIdDispotivo()).append(",")

                    .append("\"nome\": ")
                    .append(String.format("\"%s\"",r.getNomeDispositivo())).append(",")

                    .append("\"tipo\": ")
                    .append(String.format("\"%s\"", r.getTipoDispositivo())).append(",")

                    .append("\"gatewayPaiFk\": ")
                    .append(r.getGatewayPaiFk()).append(",")

                    .append("\"localizacao\":")
                    .append(String.format("\"%s\"", r.getLocalizacao())).append(",")

                    .append("}");

            if (i < lista.size() - 1) {
                sb.append(",");
            }
        }

        sb.append("]");
        return sb.toString();
    }


    public static Dispositivo extrairDispJson(String json) {

        if (!ExtracJson.checks(json, TypeObject.DISPOSITIVOS)){
            throw new IllegalArgumentException("Os parametros do json não estão no formato esperado.");
        }

        Dispositivo d = new Dispositivo();

        //d.setIdDispotivo(trataDataIn.extractDisp(json, "idDispositivoFk"));
        d.setNomeDispositivo(extrairString(json, "nome", ""));
        d.setLocalizacao(extrairString(json, "localizacao", ""));
        d.setTipoDispositivo(extrairString(json, "tipo", ""));
        d.setGatewayPaiFk(trataDataIn.extractInt(json, "gatewayPaiFk"));
        return d;
    }

}
