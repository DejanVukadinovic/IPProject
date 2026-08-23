package com.example.backend.controllers;

import com.example.backend.dtos.CompanyDtos.CreateCompanyRequest;
import com.example.backend.dtos.CompanyDtos.SetActiveRequest;
import com.example.backend.dtos.CompanyDtos.UpdateCompanyRequest;
import com.example.backend.entities.Company;
import com.example.backend.services.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping
    public List<Company> findAll(@RequestParam(required = false) String search) {
        return companyService.findAll(search);
    }

    @GetMapping("/{id}")
    public Company getById(@PathVariable Long id) {
        return companyService.getById(id);
    }

    @PostMapping
    public Company create(@Valid @RequestBody CreateCompanyRequest request) {
        return companyService.create(
                request.email(),
                request.password(),
                request.name()
        );
    }

    @PutMapping("/{id}")
    public Company update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCompanyRequest request
    ) {
        return companyService.update(id, request.name());
    }

    @PatchMapping("/{id}/active")
    public Company setActive(
            @PathVariable Long id,
            @RequestBody SetActiveRequest request
    ) {
        return companyService.setActive(id, request.active());
    }
}
