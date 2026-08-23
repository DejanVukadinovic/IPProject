package com.example.backend.dtos;

import jakarta.validation.constraints.NotNull;

public class ApplicationDtos {

    public record ApplyRequest(
            @NotNull Long studentId,
            @NotNull Long internshipId
    ) {
    }
}