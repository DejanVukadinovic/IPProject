package com.example.backend.exceptions;

import org.springframework.http.HttpStatus;

public class ExternalServiceException extends BaseApiException {

    public ExternalServiceException(String message) {
        super(HttpStatus.BAD_GATEWAY, "EXTERNAL_SERVICE_ERROR", message);
    }
}