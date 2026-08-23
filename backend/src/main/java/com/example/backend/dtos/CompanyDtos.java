package com.example.backend.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class CompanyDtos {
    public record CreateCompanyRequest(
            @Email @NotBlank String email,
            @NotBlank String password,
            @NotBlank String name
    ) {}

    public record UpdateCompanyRequest(@NotBlank String name) {}

    public record SetActiveRequest(boolean active) {}
}
