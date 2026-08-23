package com.example.backend.dtos;

import java.util.List;

public class OllamaDtos {
    public record OllamaGenerateRequest(
            String model,
            String prompt,
            boolean stream
    ) {}

    public record OllamaGenerateResponse(
            String response
    ) {}

    public record AiPayloadResponse(
            List<AiPayloadItem> payload
    ) {}

    public record AiPayloadItem(
            Long internship,
            java.math.BigDecimal score,
            String explanation
    ) {}
}