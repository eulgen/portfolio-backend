package com.portfolio.portfolio.exception;

public class TooManyRequestsException extends ApiException {

    public TooManyRequestsException(String message) {
        super(ErrorCode.TOO_MANY_REQUESTS, message);
    }
}
