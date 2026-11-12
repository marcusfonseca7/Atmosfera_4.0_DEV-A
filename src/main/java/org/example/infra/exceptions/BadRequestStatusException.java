package org.example.infra.exceptions;

public class BadRequestStatusException extends RuntimeException {
    public BadRequestStatusException(String message) {
        super(message);
    }
}
