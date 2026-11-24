package org.api.infra.web.Exception;

public class BadRequestStatusException extends RuntimeException {
    public BadRequestStatusException(String message) {
        super(message);
    }
}
