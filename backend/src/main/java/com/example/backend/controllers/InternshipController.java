package com.example.backend.controllers;

import com.example.backend.dtos.InternshipDtos.CreateInternshipRequest;
import com.example.backend.dtos.InternshipDtos.UpdateInternshipRequest;
import com.example.backend.entities.Internship;
import com.example.backend.services.InternshipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/internships")
@RequiredArgsConstructor
public class InternshipController {

    private final InternshipService internshipService;

    @GetMapping
    public List<Internship> findAll(@RequestParam(required = false) String search) {
        return internshipService.findAll(search);
    }

    @GetMapping("/active")
    public List<Internship> findActive() {
        return internshipService.findActive();
    }

    @GetMapping("/available")
    public List<Internship> findAvailable(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) Long technologyId
    ) {
        return internshipService.findAvailable(search, companyId, technologyId);
    }

    @GetMapping("/{id}")
    public Internship getById(@PathVariable Long id) {
        return internshipService.getById(id);
    }

    @GetMapping("/company/{companyId}")
    public List<Internship> findByCompany(@PathVariable Long companyId) {
        return internshipService.findByCompany(companyId);
    }

    @GetMapping("/technology/{technologyId}")
    public List<Internship> findByTechnology(@PathVariable Long technologyId) {
        return internshipService.findByTechnology(technologyId);
    }

    @PostMapping
    public Internship create(@Valid @RequestBody CreateInternshipRequest request) {
        return internshipService.create(
                request.companyId(),
                request.title(),
                request.description(),
                request.conditionsText(),
                request.startDate(),
                request.endDate(),
                request.technologyIds()
        );
    }

    @PutMapping("/{id}")
    public Internship update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateInternshipRequest request
    ) {
        return internshipService.update(
                id,
                request.title(),
                request.description(),
                request.conditionsText(),
                request.startDate(),
                request.endDate(),
                request.technologyIds()
        );
    }

    @PatchMapping("/{id}/deactivate")
    public Internship deactivate(@PathVariable Long id) {
        return internshipService.deactivate(id);
    }
}
