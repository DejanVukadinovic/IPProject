package com.example.backend.services;

import com.example.backend.entities.Application;
import com.example.backend.entities.FacultyGrade;
import com.example.backend.entities.Student;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.FacultyGradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FacultyGradeService {

    private final FacultyGradeRepository facultyGradeRepository;
    private final StudentService studentService;
    private final ApplicationService applicationService;

    public FacultyGrade getById(Long id) {
        return facultyGradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty grade not found"));
    }

    public List<FacultyGrade> findByStudent(Long studentId) {
        return facultyGradeRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<FacultyGrade> findByApplication(Long applicationId) {
        return facultyGradeRepository.findByApplicationIdOrderByCreatedAtDesc(applicationId);
    }

    public FacultyGrade create(Long studentId, Long applicationId, String grade, String comment) {
        Student student = studentService.getById(studentId);
        Application application = null;

        if (applicationId != null) {
            application = applicationService.getById(applicationId);

            if (!application.getStudent().getId().equals(studentId)) {
                throw new IllegalArgumentException("Application does not belong to student");
            }
        }

        return facultyGradeRepository.save(FacultyGrade.builder()
                .student(student)
                .application(application)
                .grade(grade.trim())
                .comment(comment == null ? null : comment.trim())
                .createdAt(LocalDateTime.now())
                .build());
    }
}