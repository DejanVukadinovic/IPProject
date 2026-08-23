package com.example.backend.services;

import com.example.backend.entities.AiRecommendation;
import com.example.backend.entities.Internship;
import com.example.backend.entities.Student;
import com.example.backend.exceptions.BadRequestException;
import com.example.backend.exceptions.ExternalServiceException;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.AiRecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiRecommendationService {

    private final AiRecommendationRepository aiRecommendationRepository;
    private final StudentService studentService;
    private final InternshipService internshipService;
    private final StudentCvService studentCvService;
    private final OllamaService ollamaService;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    public AiRecommendation getById(Long id) {
        return aiRecommendationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AI recommendation not found"));
    }

    public List<AiRecommendation> findTop5ByStudent(Long studentId) {
        return aiRecommendationRepository.findTop5ByStudentIdOrderByScoreDesc(studentId);
    }

    public List<AiRecommendation> findAllByStudent(Long studentId) {
        return aiRecommendationRepository.findByStudentIdOrderByScoreDesc(studentId);
    }

    @Transactional
    public void replaceRecommendations(Long studentId, List<RecommendationInput> recommendations) {
        if (recommendations.size() > 5) {
            throw new IllegalArgumentException("At most 5 recommendations are allowed");
        }
        Student student = studentService.getById(studentId);

        aiRecommendationRepository.deleteByStudentId(studentId);

        for (RecommendationInput input : recommendations) {
            Internship internship = internshipService.getById(input.internshipId());

            BigDecimal score = input.score();

            if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(BigDecimal.ONE) > 0) {
                throw new IllegalArgumentException("Recommendation score must be between 0 and 1");
            }

            aiRecommendationRepository.save(AiRecommendation.builder()
                    .student(student)
                    .internship(internship)
                    .score(score)
                    .explanation(input.explanation().trim())
                    .generatedAt(LocalDateTime.now())
                    .build());
        }
    }
    public List<AiRecommendation> getCurrentRecommendations(Long studentId) {
        if (recommendationsAreStale(studentId)) {
            generateAndReplaceRecommendations(studentId);
        }

        return findAllByStudent(studentId);
    }
    private boolean recommendationsAreStale(Long studentId) {
        var newestRecommendation = aiRecommendationRepository
                .findTopByStudentIdOrderByGeneratedAtDesc(studentId);

        if (newestRecommendation.isEmpty()) {
            return true;
        }

        var newestInternship = internshipService.findNewestActiveInternship();

        if (newestInternship.isPresent()
                && newestInternship.get().getCreatedAt() != null
                && newestInternship.get().getCreatedAt().isAfter(newestRecommendation.get().getGeneratedAt())) {
            return true;
        }

        var activeCv = studentCvService.getActiveCv(studentId);

        return activeCv.getCreatedAt() != null
                && activeCv.getCreatedAt().isAfter(newestRecommendation.get().getGeneratedAt());
    }
    public void generateAndReplaceRecommendations(Long studentId) {
        log.info("AI generation started for student {}", studentId);

        Student student = studentService.getById(studentId);
        var activeCv = studentCvService.getActiveCv(studentId);
        var internships = internshipService.findActive();

        log.info("AI generation input: student={}, activeCv={}, internships={}",
                studentId, activeCv.getId(), internships.size());

        String prompt = buildPrompt(student, activeCv.getAiTextSnapshot(), internships);

        log.info("Sending prompt to Ollama, length={}", prompt.length());

        String rawResponse = ollamaService.generate(prompt);

        log.info("Raw Ollama response: {}", rawResponse);

        var parsed = parseAiResponse(rawResponse);

        log.info("Parsed {} recommendations", parsed.size());

        replaceRecommendations(studentId, parsed);

        log.info("AI recommendations saved for student {}", studentId);
    }
    private String buildPrompt(Student student, String cvText, List<Internship> internships) {
        StringBuilder builder = new StringBuilder();

        builder.append("""
            You are an internship recommendation engine.

            Return ONLY valid JSON.
            Do not include markdown.
            Do not include explanations outside JSON.

            Required format:
            {
              "payload": [
                {
                  "internship": 1,
                  "score": 0.85,
                  "explanation": "Short explanation"
                }
              ]
            }

            Rules:
            - internship must be one of the provided internship IDs
            - score must be between 0 and 1
            - explanation must be short
            - recommend only relevant internships
            - return at most 5 recommendations

            Student:
            """);

        builder.append(student.getFirstName())
                .append(" ")
                .append(student.getLastName())
                .append("\n\nCV TEXT:\n")
                .append(cvText)
                .append("\n\nINTERNSHIPS:\n");

        for (Internship internship : internships) {
            builder.append("ID: ").append(internship.getId()).append("\n");
            builder.append("Title: ").append(internship.getTitle()).append("\n");
            builder.append("Description: ").append(internship.getDescription()).append("\n");

            if (internship.getCompany() != null) {
                builder.append("Company: ").append(internship.getCompany().getName()).append("\n");
            }

            if (internship.getTechnologies() != null && !internship.getTechnologies().isEmpty()) {
                builder.append("Technologies: ");
                builder.append(internship.getTechnologies()
                        .stream()
                        .map(tech -> tech.getName())
                        .toList());
                builder.append("\n");
            }

            builder.append("\n");
        }

        return builder.toString();
    }
    private List<RecommendationInput> parseAiResponse(String rawResponse) {
        try {
            String cleaned = rawResponse.trim();

            if (cleaned.startsWith("```")) {
                cleaned = cleaned
                        .replace("```json", "")
                        .replace("```", "")
                        .trim();
            }
            System.out.println("==== RAW AI RESPONSE START ====");
            System.out.println(rawResponse);
            System.out.println("==== RAW AI RESPONSE END ====");
            var parsed = objectMapper.readValue(
                    cleaned,
                    com.example.backend.dtos.OllamaDtos.AiPayloadResponse.class
            );

            if (parsed.payload() == null || parsed.payload().isEmpty()) {
                throw new BadRequestException("AI returned empty recommendation payload");
            }

            return parsed.payload()
                    .stream()
                    .map(item -> new RecommendationInput(
                            item.internship(),
                            item.score(),
                            item.explanation()
                    ))
                    .toList();

        } catch (Exception ex) {
            log.error("Failed to parse AI response. Raw response was: {}", rawResponse, ex);
            throw new ExternalServiceException("Failed to parse AI recommendation response: " + ex.getMessage());
        }
    }

    public record RecommendationInput(
            Long internshipId,
            BigDecimal score,
            String explanation
    ) {
    }
}
