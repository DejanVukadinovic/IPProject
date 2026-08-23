package com.example.backend.repositories;

import com.example.backend.entities.FacultyGrade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FacultyGradeRepository extends JpaRepository<FacultyGrade, Long> {

    List<FacultyGrade> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<FacultyGrade> findByApplicationIdOrderByCreatedAtDesc(Long applicationId);
}