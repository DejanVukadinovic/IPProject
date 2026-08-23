package com.example.backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CompanyFeedbackDtos {

    public record CreateCompanyFeedbackRequest(
            @NotNull Long applicationId,
            @NotBlank String comment
    ) {
    }
}