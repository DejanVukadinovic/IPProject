package com.example.backend.services;

import com.example.backend.entities.Application;
import com.example.backend.entities.Student;
import com.example.backend.entities.WorkDiaryEntry;
import com.example.backend.enums.ApplicationStatus;
import com.example.backend.repositories.WorkDiaryEntryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkDiaryEntryServiceTest {

    @Mock
    private WorkDiaryEntryRepository workDiaryEntryRepository;

    @Mock
    private StudentService studentService;

    @Mock
    private ApplicationService applicationService;

    @InjectMocks
    private WorkDiaryEntryService workDiaryEntryService;

    @Test
    void createDiaryForAcceptedApplication() {
        Student student = Student.builder().id(1L).build();
        Application application = Application.builder()
                .id(2L)
                .student(student)
                .status(ApplicationStatus.ACCEPTED)
                .build();

        when(studentService.getById(1L)).thenReturn(student);
        when(applicationService.getById(2L)).thenReturn(application);
        when(workDiaryEntryRepository.save(any(WorkDiaryEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WorkDiaryEntry result = workDiaryEntryService.create(
                1L,
                2L,
                LocalDate.of(2026, 6, 15),
                "Worked on backend"
        );

        assertThat(result.getStudent()).isEqualTo(student);
        assertThat(result.getApplication()).isEqualTo(application);
    }

    @Test
    void createDiaryRejectsNonAcceptedApplication() {
        Student student = Student.builder().id(1L).build();
        Application application = Application.builder()
                .id(2L)
                .student(student)
                .status(ApplicationStatus.PENDING)
                .build();

        when(studentService.getById(1L)).thenReturn(student);
        when(applicationService.getById(2L)).thenReturn(application);

        assertThatThrownBy(() -> workDiaryEntryService.create(
                1L,
                2L,
                LocalDate.now(),
                "Work"
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateChangesWeekAndActivities() {
        WorkDiaryEntry entry = WorkDiaryEntry.builder()
                .id(3L)
                .weekStartDate(LocalDate.of(2026, 6, 1))
                .activities("Old")
                .build();
        when(workDiaryEntryRepository.findById(3L)).thenReturn(Optional.of(entry));
        when(workDiaryEntryRepository.save(any(WorkDiaryEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WorkDiaryEntry result = workDiaryEntryService.update(3L, LocalDate.of(2026, 6, 8), "  Updated ");

        assertThat(result.getWeekStartDate()).isEqualTo(LocalDate.of(2026, 6, 8));
        assertThat(result.getActivities()).isEqualTo("Updated");
    }
}
