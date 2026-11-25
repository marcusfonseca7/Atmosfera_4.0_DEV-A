package org.api.service.json.TrataDataIn;



import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ExtracJson {

    public static Map<String, String> process(String json) {
        Map<String, String> values = new HashMap<>();
        if (json == null || json.isBlank()) {
            return values;
        }

        String limpo = json.trim();
        if (limpo.startsWith("{")) limpo = limpo.substring(1);
        if (limpo.endsWith("}")) limpo = limpo.substring(0, limpo.length() - 1);

        String[] parametros = limpo.split(",");

        for (String parametro : parametros) {
            String[] objects = parametro.split(":", 2);
            if (objects.length == 2) {
                String chave = objects[0].replace("\"", "").trim();
                String valor = objects[1].replace("\"", "").trim();
                values.put(chave, valor);
            }
        }

        return values;
    }

    public static boolean checks(String json, TypeObject disp){
        if (disp == null) return false;
        Map<String, String> checkJson = process(json);
        Set<String> validos;

        if (disp == TypeObject.REGISTROS){
            validos = Set.of(TypeObject.REGISTROS.getAtributos());

        }else if (disp == TypeObject.DISPOSITIVOS){
            validos = Set.of(TypeObject.DISPOSITIVOS.getAtributos());

            if (validos.size() < checkJson.size()) return false;

        }else{
            return false;
        }

        for (String chaveJson : checkJson.keySet()) {
            if (!validos.contains(chaveJson)) {
                System.out.println("Chave inválida encontrada: " + chaveJson);
                return false;
            }
        }

        return true;
    }
}