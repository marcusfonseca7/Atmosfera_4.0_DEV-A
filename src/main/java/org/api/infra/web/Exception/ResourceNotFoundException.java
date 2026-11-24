package org.api.infra.web.Exception;

public class ResourceNotFoundException extends RuntimeException {
    private String atributo;
    public ResourceNotFoundException(String message, String atributo) {
        this.atributo = atributo;
        super(message);
    }

    public String getAtributo() {
        return atributo;
    }
}
