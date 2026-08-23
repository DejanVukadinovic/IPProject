package com.example.backend.controllers;

import com.example.backend.dtos.StudentDtos.CreateStudentRequest;
import com.example.backend.dtos.StudentDtos.UpdateStudentRequest;
import com.example.backend.entities.Student;
import com.example.backend.services.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public List<Student> findAll(@RequestParam(required = false) String search) {
        return studentService.findAll(search);
    }

    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) {
        return studentService.getById(id);
    }

    @PostMapping
    public Student create(@Valid @RequestBody CreateStudentRequest request) {
        return studentService.create(
                request.email(),
                request.password(),
                request.firstName(),
                request.lastName()
        );
    }

    @PutMapping("/{id}")
    public Student update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStudentRequest request
    ) {
        return studentService.update(id, request.firstName(), request.lastName());
    }

    @PatchMapping("/{id}/deactivate")
    public void deactivate(@PathVariable Long id) {
        studentService.deactivate(id);
    }
}
