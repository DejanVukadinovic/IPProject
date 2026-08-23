package com.example.backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class FacultyGradeDtos {

    public record CreateFacultyGradeRequest(
            @NotNull Long studentId,
            Long applicationId,
            @NotBlank String grade,
            String comment
    ) {
    }
}