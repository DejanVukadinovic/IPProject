package com.example.backend.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class StudentDtos {
    public record CreateStudentRequest(
            @Email @NotBlank String email,
            @NotBlank String password,
            @NotBlank String firstName,
            @NotBlank String lastName
    ) {}

    public record UpdateStudentRequest(
            @NotBlank String firstName,
            @NotBlank String lastName
    ) {}
}
