package com.example.backend.repositories;

import com.example.backend.entities.Student;
import com.example.backend.entities.User;
import com.example.backend.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void searchesStudentsByFirstOrLastName() {
        User user = userRepository.save(User.builder()
                .email("student@test.com")
                .passwordHash("hash")
                .role(UserRole.STUDENT)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build());

        studentRepository.save(Student.builder()
                .user(user)
                .firstName("Marko")
                .lastName("Markovic")
                .build());

        List<Student> result =
                studentRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        "marko",
                        "marko"
                );

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFirstName()).isEqualTo("Marko");
    }
}