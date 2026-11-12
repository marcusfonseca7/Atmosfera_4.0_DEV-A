package org.example.service.json.TrataDataIn;

public interface TrataDataInRepository {
    Integer extractInt(String json, String key);
    Float extracFloat(String json, String key);
    int extractDisp(String json, String chave, int padrao);
}
