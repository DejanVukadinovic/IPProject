package com.example.backend.dtos;

import jakarta.validation.constraints.NotBlank;

public class TechnologyDtos {
    public record CreateTechnologyRequest(@NotBlank String name) {}
    public record UpdateTechnologyRequest(@NotBlank String name) {}
}