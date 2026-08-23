package com.example.backend.services;

import com.example.backend.entities.AiRecommendation;
import com.example.backend.entities.Internship;
import com.example.backend.entities.Student;
import com.example.backend.repositories.AiRecommendationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiRecommendationServiceTest {

    @Mock
    private AiRecommendationRepository aiRecommendationRepository;

    @Mock
    private StudentService studentService;

    @Mock
    private InternshipService internshipService;

    @InjectMocks
    private AiRecommendationService aiRecommendationService;

    @Test
    void replaceRecommendationsDeletesOldAndSavesNew() {
        Student student = Student.builder().id(1L).build();
        Internship internship = Internship.builder().id(2L).build();

        when(studentService.getById(1L)).thenReturn(student);
        when(internshipService.getById(2L)).thenReturn(internship);
        when(aiRecommendationRepository.save(any(AiRecommendation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        aiRecommendationService.replaceRecommendations(
                1L,
                List.of(new AiRecommendationService.RecommendationInput(
                        2L,
                        new BigDecimal("0.900"),
                        "Good match"
                ))
        );

        verify(aiRecommendationRepository).deleteByStudentId(1L);
        verify(aiRecommendationRepository).save(any(AiRecommendation.class));
    }

    @Test
    void replaceRecommendationsRejectsInvalidScore() {
        Student student = Student.builder().id(1L).build();
        Internship internship = Internship.builder().id(2L).build();

        when(studentService.getById(1L)).thenReturn(student);
        when(internshipService.getById(2L)).thenReturn(internship);

        assertThatThrownBy(() -> aiRecommendationService.replaceRecommendations(
                1L,
                List.of(new AiRecommendationService.RecommendationInput(
                        2L,
                        new BigDecimal("1.500"),
                        "Bad score"
                ))
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void replaceRecommendationsRejectsMoreThanFiveItems() {
        List<AiRecommendationService.RecommendationInput> recommendations = java.util.stream.IntStream.rangeClosed(1, 6)
                .mapToObj(id -> new AiRecommendationService.RecommendationInput(
                        (long) id, new BigDecimal("0.500"), "Match"
                ))
                .toList();

        assertThatThrownBy(() -> aiRecommendationService.replaceRecommendations(1L, recommendations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("At most 5 recommendations are allowed");

        verifyNoInteractions(studentService, internshipService, aiRecommendationRepository);
    }
}
