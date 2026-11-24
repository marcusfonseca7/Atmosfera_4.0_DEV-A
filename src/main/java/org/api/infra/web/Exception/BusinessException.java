package org.api.infra.web.Exception;

public class BusinessException extends RuntimeException {
    private String value;
    private String type;
    public BusinessException(String message, String value, String type) {
        this.value = value;
        this.type = type;
        super(message);
    }

    public String getType() {
        return type;
    }

    public String getValue() {
        return value;
    }
}
