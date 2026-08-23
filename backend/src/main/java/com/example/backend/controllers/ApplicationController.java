package com.example.backend.controllers;

import com.example.backend.dtos.ApplicationDtos.ApplyRequest;
import com.example.backend.entities.Application;
import com.example.backend.services.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @GetMapping("/{id}")
    public Application getById(@PathVariable Long id) {
        return applicationService.getById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<Application> findByStudent(@PathVariable Long studentId) {
        return applicationService.findByStudent(studentId);
    }

    @GetMapping("/internship/{internshipId}")
    public List<Application> findByInternship(@PathVariable Long internshipId) {
        return applicationService.findByInternship(internshipId);
    }

    @GetMapping("/company/{companyId}")
    public List<Application> findByCompany(@PathVariable Long companyId) {
        return applicationService.findByCompany(companyId);
    }

    @PostMapping
    public Application apply(@Valid @RequestBody ApplyRequest request) {
        return applicationService.apply(
                request.studentId(),
                request.internshipId()
        );
    }

    @PatchMapping("/{id}/accept")
    public Application accept(@PathVariable Long id) {
        return applicationService.accept(id);
    }

    @PatchMapping("/{id}/reject")
    public Application reject(@PathVariable Long id) {
        return applicationService.reject(id);
    }
}