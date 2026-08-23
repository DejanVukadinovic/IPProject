package com.example.backend.controllers;

import com.example.backend.dtos.StudentCvDtos.CreateStudentCvRequest;
import com.example.backend.dtos.StudentCvDtos.DownloadUrlResponse;
import com.example.backend.entities.StudentCv;
import com.example.backend.services.StudentCvService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/cvs")
@RequiredArgsConstructor
public class StudentCvController {

    private final StudentCvService studentCvService;

    @GetMapping("/student/{studentId}/active")
    public StudentCv getActiveCv(@PathVariable Long studentId) {
        return studentCvService.getActiveCv(studentId);
    }

    @GetMapping("/student/{studentId}")
    public List<StudentCv> findByStudent(@PathVariable Long studentId) {
        return studentCvService.findByStudent(studentId);
    }

    @PostMapping
    public StudentCv create(@Valid @RequestBody CreateStudentCvRequest request) {
        return studentCvService.createNewCv(
                request.studentId(),
                request.europassJson(),
                request.aiTextSnapshot()
        );
    }

    @PostMapping(value = "/with-photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public StudentCv createWithPhoto(
            @RequestPart("cv") @Valid CreateStudentCvRequest request,
            @RequestPart(value = "photo", required = false) MultipartFile photo
    ) {
        return studentCvService.createNewCv(
                request.studentId(), request.europassJson(), request.aiTextSnapshot(), photo
        );
    }

    @GetMapping("/{id}/pdf")
    public DownloadUrlResponse downloadPdf(@PathVariable Long id) {
        return new DownloadUrlResponse(studentCvService.createPdfDownloadUrl(id));
    }
}
