package org.api.infra.web.statusCode;

public enum Status {

    OK(200),
    CREATED(201),
    BAD_REQUEST(400),
    NO_CONTENT(204),
    FORBIDDEN(403),
    NOT_FOUND(404),
    METHOD_NOT_ALLOWED(405),
    SERVICE_UNAVAILABLE(503),
    UNPROCESSABLE_ENTITY(422),
    INTERNAL_SERVER_ERROR(500),;

    private final int code;

    Status(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
