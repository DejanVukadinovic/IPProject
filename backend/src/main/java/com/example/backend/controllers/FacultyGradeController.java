package com.example.backend.controllers;

import com.example.backend.dtos.FacultyGradeDtos.CreateFacultyGradeRequest;
import com.example.backend.entities.FacultyGrade;
import com.example.backend.services.FacultyGradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faculty-grades")
@RequiredArgsConstructor
public class FacultyGradeController {

    private final FacultyGradeService facultyGradeService;

    @GetMapping("/{id}")
    public FacultyGrade getById(@PathVariable Long id) {
        return facultyGradeService.getById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<FacultyGrade> findByStudent(@PathVariable Long studentId) {
        return facultyGradeService.findByStudent(studentId);
    }

    @GetMapping("/application/{applicationId}")
    public List<FacultyGrade> findByApplication(@PathVariable Long applicationId) {
        return facultyGradeService.findByApplication(applicationId);
    }

    @PostMapping
    public FacultyGrade create(@Valid @RequestBody CreateFacultyGradeRequest request) {
        return facultyGradeService.create(
                request.studentId(),
                request.applicationId(),
                request.grade(),
                request.comment()
        );
    }
}