package com.example.backend.repositories;

import com.example.backend.entities.AiRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface AiRecommendationRepository extends JpaRepository<AiRecommendation, Long> {

    List<AiRecommendation> findByStudentIdOrderByScoreDesc(Long studentId);

    List<AiRecommendation> findTop5ByStudentIdOrderByScoreDesc(Long studentId);

    Optional<AiRecommendation> findTopByStudentIdOrderByGeneratedAtDesc(Long studentId);

    @Transactional
    void deleteByStudentId(Long studentId);
}