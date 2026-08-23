package com.example.backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Set;

public class InternshipDtos {
    public record CreateInternshipRequest(
            @NotNull Long companyId,
            @NotBlank String title,
            @NotBlank String description,
            String conditionsText,
            LocalDate startDate,
            LocalDate endDate,
            Set<Long> technologyIds
    ) {}

    public record UpdateInternshipRequest(
            @NotBlank String title,
            @NotBlank String description,
            String conditionsText,
            LocalDate startDate,
            LocalDate endDate,
            Set<Long> technologyIds
    ) {}
}
