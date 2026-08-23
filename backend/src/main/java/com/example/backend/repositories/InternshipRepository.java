package com.example.backend.repositories;

import com.example.backend.entities.Internship;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InternshipRepository extends JpaRepository<Internship, Long> {

    List<Internship> findByTitleContainingIgnoreCase(String title);

    List<Internship> findByActive(boolean active);

    List<Internship> findByCompanyId(Long companyId);

    List<Internship> findByCompanyIdAndActive(Long companyId, boolean active);

    List<Internship> findByTechnologiesId(Long technologyId);

    List<Internship> findByCompanyNameContainingIgnoreCase(String companyName);

    List<Internship> findByActiveTrue();

    Optional<Internship> findTopByActiveTrueOrderByCreatedAtDesc();
}