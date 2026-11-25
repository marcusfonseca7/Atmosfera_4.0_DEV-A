package org.api.service.json.TrataDataIn;

public interface TrataDataInRepository {
    Integer extractInt(String json, String key);
    Float extracFloat(String json, String key);
    int extractIntNotNull(String json, String key);
    float extractFloatNotNull(String json, String key);
    int extractDisp(String json, String chave, int padrao);
}
