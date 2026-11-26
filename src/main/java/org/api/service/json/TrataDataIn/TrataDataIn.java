package org.api.service.json.TrataDataIn;

import org.api.infra.web.Exception.BadRequestStatusException;
import org.api.infra.web.Exception.BusinessException;
import org.api.infra.web.Exception.ValidationException;

import javax.swing.*;
import java.util.Map;

public final class TrataDataIn implements TrataDataInRepository {

    @Override
    public Integer extractInt(String json, String key) {
        try {
            Map<String, String> newJson = ExtracJson.process(json);
            String value = newJson.get(key);
            if (value == null) return null;

            return Integer.parseInt(value);
        }catch (ValidationException e){
            throw new ValidationException("Dado com chave '"+key+"' não é um número");
        }

    }

    @Override
    public Float extracFloat(String json, String key) {
        System.out.println("Chave: "  +key);
        try {
            Map<String, String> newJson = ExtracJson.process(json);
            String value = newJson.get(key);
            if (value == null) return null;

            return Float.parseFloat(value);

        }catch (IllegalArgumentException e){
            throw new IllegalArgumentException(String.format("Dado com chave '%s' não é um número", key));
        }

    }

    @Override
    public int extractIntNotNull(String json, String key) {
        try {
            Map<String, String> newJson = ExtracJson.process(json);
            String value = newJson.get(key);
            if (value == null) throw new BusinessException(String.format("O tipo '%s' é obrigatório", key), key, "int");

            return Integer.parseInt(value);
        }catch (ValidationException e){
            throw new ValidationException("Dado com chave '"+key+"' não é um número");
        }
    }

    @Override
    public float extractFloatNotNull(String json, String key) {
        System.out.println("Chave: "  +key);
        try {
            Map<String, String> newJson = ExtracJson.process(json);
            String value = newJson.get(key);
            if (value == null) throw new BusinessException(String.format("O tipo '%s' é obrigatório", key), key, "int");

            return Float.parseFloat(value);

        }catch (IllegalArgumentException e){
            throw new IllegalArgumentException(String.format("Dado com chave '%s' não é um número", key));
        }
    }

    @Override
    public int extractDisp(String json, String key) {

        try {
            Map<String, String> newJson = ExtracJson.process(json);
            String value = newJson.get(key);
            System.out.println(value);
            if (value == null) throw new IllegalAccessException("'id_dispositivo' é obrigatório");

            return Integer.parseInt(value);

        } catch (Exception e) {
            System.out.println("Teste");
            throw new BusinessException("O parametro 'idDispositivoFk' não é do tipo 'int'", "idDispositivoFk", "int");
        }
    }

    @Override
    public String extractString(String json, String key) {
        Map<String, String> newJson = ExtracJson.process(json);
        String value = newJson.get(key);

        return value;
    }

    @Override
    public String extractStringNotNull(String json, String key) {
        Map<String, String> newJson = ExtracJson.process(json);
        String value = newJson.get(key);

        System.out.printf("Extraindo %d\n", key);
        if(value == null) throw new BusinessException(String.format("'%s' é obrigatório", key), key, "String");

        return value;
    }
}
