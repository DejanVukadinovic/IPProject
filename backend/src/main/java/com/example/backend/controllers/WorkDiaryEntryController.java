package com.example.backend.controllers;

import com.example.backend.dtos.WorkDiaryEntryDtos.CreateWorkDiaryEntryRequest;
import com.example.backend.dtos.WorkDiaryEntryDtos.UpdateWorkDiaryEntryRequest;
import com.example.backend.entities.WorkDiaryEntry;
import com.example.backend.services.WorkDiaryEntryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/diary")
@RequiredArgsConstructor
public class WorkDiaryEntryController {

    private final WorkDiaryEntryService workDiaryEntryService;

    @GetMapping("/{id}")
    public WorkDiaryEntry getById(@PathVariable Long id) {
        return workDiaryEntryService.getById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<WorkDiaryEntry> findByStudent(@PathVariable Long studentId) {
        return workDiaryEntryService.findByStudent(studentId);
    }

    @GetMapping("/application/{applicationId}")
    public List<WorkDiaryEntry> findByApplication(@PathVariable Long applicationId) {
        return workDiaryEntryService.findByApplication(applicationId);
    }

    @GetMapping("/company/{companyId}")
    public List<WorkDiaryEntry> findByCompany(@PathVariable Long companyId) {
        return workDiaryEntryService.findByCompany(companyId);
    }

    @PostMapping
    public WorkDiaryEntry create(@Valid @RequestBody CreateWorkDiaryEntryRequest request) {
        return workDiaryEntryService.create(
                request.studentId(),
                request.applicationId(),
                request.weekStartDate(),
                request.activities()
        );
    }

    @PutMapping("/{id}")
    public WorkDiaryEntry update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateWorkDiaryEntryRequest request
    ) {
        return workDiaryEntryService.update(id, request.weekStartDate(), request.activities());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        workDiaryEntryService.delete(id);
    }
}
