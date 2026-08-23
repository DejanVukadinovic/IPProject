package com.example.backend.exceptions;

import org.springframework.http.HttpStatus;

public interface ApiException {

    HttpStatus getStatus();

    String getErrorCode();

    String getMessage();
}