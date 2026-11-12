package org.example.service.json.TrataDataIn;

public final class JsonSimples {

    private JsonSimples() {}

    public static String paraJson(Object... paresChaveValor) {
        if (paresChaveValor.length % 2 != 0) {
            throw new IllegalArgumentException("Informe pares chave/valor");
        }
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < paresChaveValor.length; i += 2) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(escapar(String.valueOf(paresChaveValor[i]))).append("\":");
            sb.append(valor(paresChaveValor[i + 1]));
        }
        return sb.append("}").toString();
    }

    private static String valor(Object v) {
        if (v == null) return "null";
        if (v instanceof Number || v instanceof Boolean) return v.toString();
        return "\"" + escapar(v.toString()) + "\"";
    }

    private static String escapar(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }


    private static String extrairValor(String json, String chave) {
        int pos = json.indexOf("\"" + chave + "\"");
        if (pos < 0){
            return null;
        }

        int i = json.indexOf(':', pos);
        if (i < 0) {
            return null;
        }
        i++;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;

        if (i < json.length() && json.charAt(i) == '"') {
            StringBuilder sb = new StringBuilder();
            for (i++; i < json.length(); i++) {
                char c = json.charAt(i);
                if (c == '\\' && i + 1 < json.length()) { sb.append(json.charAt(++i)); }
                else if (c == '"') break;
                else sb.append(c);
            }
            return sb.toString();
        }

        int fim = i;
        while (fim < json.length() && ",}]".indexOf(json.charAt(fim)) < 0) fim++;

        return json.substring(i, fim).trim();
    }

    public static String extrairString(String json, String chave, String padrao) {
        String v = extrairValor(json, chave);
        return v == null ? padrao : v;
    }

    public static float extrairFloat(String json, String chave, float padrao) {
        try { return Float.parseFloat(extrairValor(json, chave)); }
        catch (Exception e) { return padrao; }
    }

    public static int extrairInt(String json, String chave, int padrao) {
        try { return Integer.parseInt(extrairValor(json, chave)); }
        catch (Exception e) { return padrao; }
    }

}