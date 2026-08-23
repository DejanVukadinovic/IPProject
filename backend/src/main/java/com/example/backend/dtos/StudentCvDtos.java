package com.example.backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class StudentCvDtos {

    public record DownloadUrlResponse(String downloadUrl) {
    }

    public record CreateStudentCvRequest(
            @NotNull Long studentId,
            @NotBlank String europassJson,
            @NotBlank String aiTextSnapshot
    ) {
    }
}
