package com.example.backend.services;

import com.example.backend.entities.Student;
import com.example.backend.entities.User;
import com.example.backend.enums.UserRole;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserService userService;

    public List<Student> findAll(String search) {
        if (search == null || search.isBlank()) {
            return studentRepository.findAll();
        }
        return studentRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(search, search);
    }

    public Student getById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    public Student getByUserId(Long userId) {
        return studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    public Student create(String email, String passwordHash, String firstName, String lastName) {
        User user = userService.create(email, passwordHash, UserRole.STUDENT);

        return studentRepository.save(Student.builder()
                .user(user)
                .firstName(firstName.trim())
                .lastName(lastName.trim())
                .build());
    }

    public Student update(Long id, String firstName, String lastName) {
        Student student = getById(id);
        student.setFirstName(firstName.trim());
        student.setLastName(lastName.trim());
        return studentRepository.save(student);
    }

    public void deactivate(Long id) {
        Student student = getById(id);
        userService.setActive(student.getUser().getId(), false);
    }
}