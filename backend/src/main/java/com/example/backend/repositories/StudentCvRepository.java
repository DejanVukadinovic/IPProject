package com.example.backend.repositories;

import com.example.backend.entities.StudentCv;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentCvRepository extends JpaRepository<StudentCv, Long> {

    Optional<StudentCv> findByStudentIdAndActive(Long studentId, boolean active);

    List<StudentCv> findByStudentIdOrderByCreatedAtDesc(Long studentId);
}