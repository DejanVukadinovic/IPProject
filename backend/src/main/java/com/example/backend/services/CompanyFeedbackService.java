package com.example.backend.services;

import com.example.backend.entities.Application;
import com.example.backend.entities.CompanyFeedback;
import com.example.backend.enums.ApplicationStatus;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.CompanyFeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyFeedbackService {

    private final CompanyFeedbackRepository companyFeedbackRepository;
    private final ApplicationService applicationService;

    public CompanyFeedback getById(Long id) {
        return companyFeedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company feedback not found"));
    }

    public List<CompanyFeedback> findByApplication(Long applicationId) {
        return companyFeedbackRepository.findByApplicationIdOrderByCreatedAtDesc(applicationId);
    }

    public List<CompanyFeedback> findByStudent(Long studentId) {
        return companyFeedbackRepository.findByApplicationStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<CompanyFeedback> findByCompany(Long companyId) {
        return companyFeedbackRepository.findByApplicationInternshipCompanyIdOrderByCreatedAtDesc(companyId);
    }

    public CompanyFeedback create(Long applicationId, String comment) {
        Application application = applicationService.getById(applicationId);

        if (application.getStatus() != ApplicationStatus.ACCEPTED) {
            throw new IllegalArgumentException("Feedback can only be added for accepted applications");
        }

        return companyFeedbackRepository.save(CompanyFeedback.builder()
                .application(application)
                .comment(comment.trim())
                .createdAt(LocalDateTime.now())
                .build());
    }
}