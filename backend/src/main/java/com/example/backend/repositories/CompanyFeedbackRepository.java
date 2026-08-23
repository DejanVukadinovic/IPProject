package com.example.backend.repositories;

import com.example.backend.entities.CompanyFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompanyFeedbackRepository extends JpaRepository<CompanyFeedback, Long> {

    List<CompanyFeedback> findByApplicationIdOrderByCreatedAtDesc(Long applicationId);

    List<CompanyFeedback> findByApplicationStudentIdOrderByCreatedAtDesc(Long studentId);

    List<CompanyFeedback> findByApplicationInternshipCompanyIdOrderByCreatedAtDesc(Long companyId);
}