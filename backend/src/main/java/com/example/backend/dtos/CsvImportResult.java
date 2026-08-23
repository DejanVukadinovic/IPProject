package com.example.backend.dtos;

public record CsvImportResult(
        int created,
        int skipped
) {
}