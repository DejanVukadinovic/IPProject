package com.example.backend.services;

import com.example.backend.entities.Student;
import com.example.backend.entities.StudentCv;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.StudentCvRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentCvService {

    private final StudentCvRepository studentCvRepository;
    private final StudentService studentService;
    private final EuropassCvGeneratorService europassCvGeneratorService;
    private final MinioStorageService minioStorageService;

    public StudentCv getById(Long id) {
        return studentCvRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CV not found"));
    }

    public StudentCv getActiveCv(Long studentId) {
        return studentCvRepository.findByStudentIdAndActive(studentId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Active CV not found"));
    }

    public List<StudentCv> findByStudent(Long studentId) {
        return studentCvRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    @Transactional
    public StudentCv createNewCv(Long studentId, String europassJson, String aiTextSnapshot) {
        return createNewCv(studentId, europassJson, aiTextSnapshot, null);
    }

    @Transactional
    public StudentCv createNewCv(
            Long studentId,
            String europassJson,
            String aiTextSnapshot,
            MultipartFile photo
    ) {
        Student student = studentService.getById(studentId);
        byte[] pdfBytes = europassCvGeneratorService.generatePdf(europassJson);
        String pdfObjectKey = minioStorageService.uploadCvPdf(studentId, pdfBytes);
        String photoObjectKey = uploadPhoto(studentId, photo);
        studentCvRepository.findByStudentIdAndActive(studentId, true)
                .ifPresent(existing -> {
                    existing.setActive(false);
                    studentCvRepository.save(existing);
                });
        return studentCvRepository.save(StudentCv.builder()
                .student(student)
                .europassJson(europassJson)
                .aiTextSnapshot(aiTextSnapshot)
                .pdfObjectKey(pdfObjectKey)
                .profileImageObjectKey(photoObjectKey)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build());
    }

    public String createPdfDownloadUrl(Long cvId) {
        return minioStorageService.createCvPdfDownloadUrl(getById(cvId).getPdfObjectKey());
    }

    private String uploadPhoto(Long studentId, MultipartFile photo) {
        if (photo == null || photo.isEmpty()) {
            return null;
        }
        String contentType = photo.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("CV photo must be an image");
        }
        try {
            return minioStorageService.uploadCvPhoto(studentId, photo.getBytes(), contentType);
        } catch (java.io.IOException ex) {
            throw new IllegalArgumentException("Failed to read CV photo");
        }
    }
}
