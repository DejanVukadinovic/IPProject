package com.example.backend.services;

import com.example.backend.dtos.CsvImportResult;
import com.example.backend.exceptions.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class CsvImportService {

    private final StudentService studentService;
    private final UserService userService;

    public CsvImportResult importStudents(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("CSV file is required");
        }

        int created = 0;
        int skipped = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)
        )) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                if (line.isBlank()) {
                    skipped++;
                    continue;
                }

                String[] parts = line.split(",");

                if (parts.length < 4) {
                    skipped++;
                    continue;
                }

                String email = parts[0].trim();
                String passwordHash = parts[1].trim();
                String firstName = parts[2].trim();
                String lastName = parts[3].trim();

                if (email.isBlank() || passwordHash.isBlank() || firstName.isBlank() || lastName.isBlank()) {
                    skipped++;
                    continue;
                }

                if (userService.existsByEmail(email)) {
                    skipped++;
                    continue;
                }

                studentService.create(email, passwordHash, firstName, lastName);
                created++;
            }

            return new CsvImportResult(created, skipped);

        } catch (Exception ex) {
            throw new BadRequestException("Failed to import students from CSV");
        }
    }
}