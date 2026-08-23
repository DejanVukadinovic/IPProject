package com.example.backend.services;

import com.example.backend.entities.Application;
import com.example.backend.entities.FacultyGrade;
import com.example.backend.entities.Student;
import com.example.backend.repositories.FacultyGradeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FacultyGradeServiceTest {

    @Mock
    private FacultyGradeRepository facultyGradeRepository;

    @Mock
    private StudentService studentService;

    @Mock
    private ApplicationService applicationService;

    @InjectMocks
    private FacultyGradeService facultyGradeService;

    @Test
    void createLinksGradeToStudentsOwnApplicationAndTrimsText() {
        Student student = Student.builder().id(1L).build();
        Application application = Application.builder().id(2L).student(student).build();
        when(studentService.getById(1L)).thenReturn(student);
        when(applicationService.getById(2L)).thenReturn(application);
        when(facultyGradeRepository.save(any(FacultyGrade.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FacultyGrade result = facultyGradeService.create(1L, 2L, " 10 ", "  Strong work ");

        assertThat(result.getStudent()).isEqualTo(student);
        assertThat(result.getApplication()).isEqualTo(application);
        assertThat(result.getGrade()).isEqualTo("10");
        assertThat(result.getComment()).isEqualTo("Strong work");
    }

    @Test
    void createRejectsApplicationThatBelongsToAnotherStudent() {
        Student student = Student.builder().id(1L).build();
        Student anotherStudent = Student.builder().id(3L).build();
        when(studentService.getById(1L)).thenReturn(student);
        when(applicationService.getById(2L)).thenReturn(
                Application.builder().id(2L).student(anotherStudent).build()
        );

        assertThatThrownBy(() -> facultyGradeService.create(1L, 2L, "10", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Application does not belong to student");
    }
}
