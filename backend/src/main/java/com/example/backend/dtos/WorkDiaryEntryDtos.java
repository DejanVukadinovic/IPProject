package com.example.backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class WorkDiaryEntryDtos {

    public record CreateWorkDiaryEntryRequest(
            @NotNull Long studentId,
            Long applicationId,
            @NotNull LocalDate weekStartDate,
            @NotBlank String activities
    ) {
    }

    public record UpdateWorkDiaryEntryRequest(
            @NotNull LocalDate weekStartDate,
            @NotBlank String activities
    ) {
    }
}
