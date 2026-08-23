package com.example.backend.dtos;

public record ErrorResponse(
        int status,
        String error,
        String message
) {
}