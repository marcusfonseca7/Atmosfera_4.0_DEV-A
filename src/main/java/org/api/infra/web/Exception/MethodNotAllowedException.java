package org.api.infra.web.Exception;

public class MethodNotAllowedException extends RuntimeException {
    private final String method;
    public MethodNotAllowedException(String message, String method) {
        this.method = method;
        super(message);
    }

    public String getMethod() {
        return this.method;
    }
}
