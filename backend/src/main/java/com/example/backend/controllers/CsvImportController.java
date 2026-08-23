package com.example.backend.controllers;

import com.example.backend.dtos.CsvImportResult;
import com.example.backend.services.CsvImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
public class CsvImportController {

    private final CsvImportService csvImportService;

    @PostMapping("/students")
    public CsvImportResult importStudents(@RequestParam("file") MultipartFile file) {
        return csvImportService.importStudents(file);
    }
}