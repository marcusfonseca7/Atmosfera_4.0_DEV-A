package org.example.service.exceptions;

public class BadRequestStatusException extends RuntimeException {
    public BadRequestStatusException(String message) {
        super(message);
    }
}
