package com.portfolio.portfolio.exception;

/** Base des erreurs métier : le message est renvoyé au client. */
public abstract class ApiException extends RuntimeException {

    private final ErrorCode code;

    protected ApiException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public ErrorCode getCode() {
        return code;
    }
}
