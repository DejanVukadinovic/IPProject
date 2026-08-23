package com.example.backend.repositories;

import com.example.backend.entities.Application;
import com.example.backend.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Optional<Application> findByStudentIdAndInternshipId(Long studentId, Long internshipId);

    boolean existsByStudentIdAndInternshipId(Long studentId, Long internshipId);

    List<Application> findByStudentId(Long studentId);

    List<Application> findByInternshipId(Long internshipId);

    List<Application> findByInternshipCompanyId(Long companyId);

    List<Application> findByStatus(ApplicationStatus status);

    List<Application> findByStudentIdAndStatus(Long studentId, ApplicationStatus status);

    List<Application> findByInternshipCompanyIdAndStatus(Long companyId, ApplicationStatus status);
}