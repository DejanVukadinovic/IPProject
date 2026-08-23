package com.example.backend.exceptions;

import org.springframework.http.HttpStatus;

public abstract class BaseApiException extends RuntimeException implements ApiException {

    private final HttpStatus status;
    private final String errorCode;

    protected BaseApiException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    @Override
    public HttpStatus getStatus() {
        return status;
    }

    @Override
    public String getErrorCode() {
        return errorCode;
    }
}