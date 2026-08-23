package com.example.backend.controllers;

import com.example.backend.dtos.CompanyFeedbackDtos.CreateCompanyFeedbackRequest;
import com.example.backend.entities.CompanyFeedback;
import com.example.backend.services.CompanyFeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/company-feedback")
@RequiredArgsConstructor
public class CompanyFeedbackController {

    private final CompanyFeedbackService companyFeedbackService;

    @GetMapping("/{id}")
    public CompanyFeedback getById(@PathVariable Long id) {
        return companyFeedbackService.getById(id);
    }

    @GetMapping("/application/{applicationId}")
    public List<CompanyFeedback> findByApplication(@PathVariable Long applicationId) {
        return companyFeedbackService.findByApplication(applicationId);
    }

    @GetMapping("/student/{studentId}")
    public List<CompanyFeedback> findByStudent(@PathVariable Long studentId) {
        return companyFeedbackService.findByStudent(studentId);
    }

    @GetMapping("/company/{companyId}")
    public List<CompanyFeedback> findByCompany(@PathVariable Long companyId) {
        return companyFeedbackService.findByCompany(companyId);
    }

    @PostMapping
    public CompanyFeedback create(@Valid @RequestBody CreateCompanyFeedbackRequest request) {
        return companyFeedbackService.create(
                request.applicationId(),
                request.comment()
        );
    }
}