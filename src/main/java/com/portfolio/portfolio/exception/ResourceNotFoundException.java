package com.portfolio.portfolio.exception;

public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(ErrorCode.NOT_FOUND, message);
    }

    public ResourceNotFoundException() {
        this(ErrorCode.NOT_FOUND.message());
    }
}
