package org.example.service.json.TrataDataIn;

public final class TrataDataIn implements TrataDataInRepository {

    @Override
    public Integer extractInt(String json, String key) {
        try {
            String busca = "\"" + key + "\":";
            int posicao = json.indexOf(busca);

            if (posicao < 0) {
                return null;
            }

            int inicio = posicao + busca.length();
            int fim = json.indexOf(",", inicio);

            if (fim == -1) {
                fim = json.indexOf("}", inicio);
            }

            return Integer.parseInt(json.substring(inicio, fim).trim());
        }catch (RuntimeException e){
            return null;
        }

    }

    @Override
    public Float extracFloat(String json, String key) {
        try {
            String busca = "\"" + key + "\":";
            int posicao = json.indexOf(busca);

            if (posicao < 0) {
                return null;
            }

            int inicio = posicao + busca.length();
            int fim = json.indexOf(",", inicio);

            if (fim == -1) {
                fim = json.indexOf("}", inicio);
            }

            return Float.parseFloat(json.substring(inicio, fim).trim());
        }catch (RuntimeException e){
            System.out.println(e.getMessage());
            return null;
        }

    }

    @Override
    public int extractDisp(
            String json, String chave, int padrao) {

        try {
            String busca = "\"" + chave + "\":";
            int posicao = json.indexOf(busca);

            if (posicao < 0) {
                return padrao;
            }

            int inicio = posicao + busca.length();
            int fim = json.indexOf(",", inicio);

            if (fim == -1) {
                fim = json.indexOf("}", inicio);
            }

            return Integer.parseInt(
                    json.substring(inicio, fim).trim());

        } catch (Exception e) {
            return padrao;
        }
    }
}
