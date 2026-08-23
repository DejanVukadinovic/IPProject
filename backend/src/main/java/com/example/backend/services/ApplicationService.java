package com.example.backend.services;

import com.example.backend.entities.Application;
import com.example.backend.entities.Internship;
import com.example.backend.entities.Student;
import com.example.backend.enums.ApplicationStatus;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentService studentService;
    private final InternshipService internshipService;

    public Application getById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
    }

    public List<Application> findByStudent(Long studentId) {
        return applicationRepository.findByStudentId(studentId);
    }

    public List<Application> findByInternship(Long internshipId) {
        return applicationRepository.findByInternshipId(internshipId);
    }

    public List<Application> findByCompany(Long companyId) {
        return applicationRepository.findByInternshipCompanyId(companyId);
    }

    public Application apply(Long studentId, Long internshipId) {
        if (applicationRepository.existsByStudentIdAndInternshipId(studentId, internshipId)) {
            throw new IllegalArgumentException("Student already applied to this internship");
        }

        Student student = studentService.getById(studentId);
        Internship internship = internshipService.getById(internshipId);

        if (!internship.isActive()) {
            throw new IllegalArgumentException("Cannot apply to inactive internship");
        }

        return applicationRepository.save(Application.builder()
                .student(student)
                .internship(internship)
                .status(ApplicationStatus.PENDING)
                .appliedAt(LocalDateTime.now())
                .build());
    }

    public Application accept(Long applicationId) {
        Application application = getById(applicationId);

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalArgumentException("Only pending applications can be accepted");
        }

        application.setStatus(ApplicationStatus.ACCEPTED);
        application.setDecidedAt(LocalDateTime.now());
        return applicationRepository.save(application);
    }

    public Application reject(Long applicationId) {
        Application application = getById(applicationId);

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalArgumentException("Only pending applications can be rejected");
        }

        application.setStatus(ApplicationStatus.REJECTED);
        application.setDecidedAt(LocalDateTime.now());
        return applicationRepository.save(application);
    }
}