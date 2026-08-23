package com.example.backend.services;

import com.example.backend.entities.*;
import com.example.backend.enums.ApplicationStatus;
import com.example.backend.repositories.ApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private StudentService studentService;

    @Mock
    private InternshipService internshipService;

    @InjectMocks
    private ApplicationService applicationService;

    @Test
    void applyCreatesPendingApplication() {
        Student student = Student.builder().id(1L).build();
        Internship internship = Internship.builder().id(2L).active(true).build();

        when(applicationRepository.existsByStudentIdAndInternshipId(1L, 2L)).thenReturn(false);
        when(studentService.getById(1L)).thenReturn(student);
        when(internshipService.getById(2L)).thenReturn(internship);
        when(applicationRepository.save(any(Application.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Application result = applicationService.apply(1L, 2L);

        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.PENDING);
        assertThat(result.getStudent()).isEqualTo(student);
        assertThat(result.getInternship()).isEqualTo(internship);
    }

    @Test
    void applyRejectsDuplicateApplication() {
        when(applicationRepository.existsByStudentIdAndInternshipId(1L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> applicationService.apply(1L, 2L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void applyRejectsInactiveInternship() {
        Student student = Student.builder().id(1L).build();
        Internship internship = Internship.builder().id(2L).active(false).build();

        when(applicationRepository.existsByStudentIdAndInternshipId(1L, 2L)).thenReturn(false);
        when(studentService.getById(1L)).thenReturn(student);
        when(internshipService.getById(2L)).thenReturn(internship);

        assertThatThrownBy(() -> applicationService.apply(1L, 2L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void acceptOnlyPendingApplication() {
        Application application = Application.builder()
                .id(1L)
                .status(ApplicationStatus.PENDING)
                .appliedAt(LocalDateTime.now())
                .build();

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any(Application.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Application result = applicationService.accept(1L);

        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.ACCEPTED);
        assertThat(result.getDecidedAt()).isNotNull();
    }

    @Test
    void rejectFailsForAlreadyAcceptedApplication() {
        Application application = Application.builder()
                .id(1L)
                .status(ApplicationStatus.ACCEPTED)
                .build();

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> applicationService.reject(1L))
                .isInstanceOf(IllegalArgumentException.class);
    }
}