package com.example.backend.services;

import com.example.backend.entities.Student;
import com.example.backend.entities.User;
import com.example.backend.enums.UserRole;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private StudentService studentService;

    @Test
    void findAllWithoutSearchReturnsAll() {
        when(studentRepository.findAll()).thenReturn(List.of(Student.builder().id(1L).build()));

        var result = studentService.findAll(null);

        assertThat(result).hasSize(1);
        verify(studentRepository).findAll();
    }

    @Test
    void findAllWithSearchSearchesFirstAndLastName() {
        when(studentRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase("marko", "marko"))
                .thenReturn(List.of(Student.builder().id(1L).firstName("Marko").build()));

        var result = studentService.findAll("marko");

        assertThat(result).hasSize(1);
    }

    @Test
    void createCreatesUserAndStudent() {
        User user = User.builder().id(1L).email("s@test.com").role(UserRole.STUDENT).build();

        when(userService.create("s@test.com", "hash", UserRole.STUDENT)).thenReturn(user);
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Student result = studentService.create("s@test.com", "hash", " Marko ", " Markovic ");

        assertThat(result.getUser()).isEqualTo(user);
        assertThat(result.getFirstName()).isEqualTo("Marko");
        assertThat(result.getLastName()).isEqualTo("Markovic");
    }

    @Test
    void updateChangesNames() {
        Student student = Student.builder().id(1L).firstName("Old").lastName("Name").build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Student result = studentService.update(1L, "New", "Surname");

        assertThat(result.getFirstName()).isEqualTo("New");
        assertThat(result.getLastName()).isEqualTo("Surname");
    }

    @Test
    void deactivateDisablesLinkedUser() {
        User user = User.builder().id(10L).build();
        Student student = Student.builder().id(1L).user(user).build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        studentService.deactivate(1L);

        verify(userService).setActive(10L, false);
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}