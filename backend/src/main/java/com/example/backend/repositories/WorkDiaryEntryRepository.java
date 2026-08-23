package com.example.backend.repositories;

import com.example.backend.entities.WorkDiaryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkDiaryEntryRepository extends JpaRepository<WorkDiaryEntry, Long> {

    List<WorkDiaryEntry> findByStudentIdOrderByWeekStartDateDesc(Long studentId);

    List<WorkDiaryEntry> findByApplicationIdOrderByWeekStartDateDesc(Long applicationId);

    List<WorkDiaryEntry> findByApplicationInternshipCompanyIdOrderByWeekStartDateDesc(Long companyId);
}