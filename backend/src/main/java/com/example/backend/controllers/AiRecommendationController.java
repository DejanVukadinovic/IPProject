package com.example.backend.controllers;

import com.example.backend.dtos.AiRecommendationDtos.ReplaceRecommendationsRequest;
import com.example.backend.entities.AiRecommendation;
import com.example.backend.services.AiRecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai-recommendations")
@RequiredArgsConstructor
public class AiRecommendationController {

    private final AiRecommendationService aiRecommendationService;

    @GetMapping("/{id}")
    public AiRecommendation getById(@PathVariable Long id) {
        return aiRecommendationService.getById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<AiRecommendation> getCurrentRecommendations(@PathVariable Long studentId) {
        return aiRecommendationService.getCurrentRecommendations(studentId);
    }

    @GetMapping("/student/{studentId}/top")
    public List<AiRecommendation> findTop5ByStudent(@PathVariable Long studentId) {
        return aiRecommendationService.findTop5ByStudent(studentId);
    }

    @PostMapping("/replace")
    public void replaceRecommendations(@Valid @RequestBody ReplaceRecommendationsRequest request) {
        aiRecommendationService.replaceRecommendations(
                request.studentId(),
                request.recommendations()
                        .stream()
                        .map(item -> new AiRecommendationService.RecommendationInput(
                                item.internshipId(),
                                item.score(),
                                item.explanation()
                        ))
                        .toList()
        );
    }
    @PostMapping("/student/{studentId}/generate")

    public void generate(@PathVariable Long studentId) {
        aiRecommendationService.generateAndReplaceRecommendations(studentId);

    }
}