package com.example.backend.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class AiRecommendationDtos {

    public record RecommendationItemRequest(
            @NotNull Long internshipId,

            @NotNull
            @DecimalMin("0.0")
            @DecimalMax("1.0")
            BigDecimal score,

            @NotBlank String explanation
    ) {
    }

    public record ReplaceRecommendationsRequest(
            @NotNull Long studentId,

            @NotEmpty
            List<@Valid RecommendationItemRequest> recommendations
    ) {
    }
}