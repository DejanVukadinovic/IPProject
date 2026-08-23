package com.example.backend.services;

import com.example.backend.entities.User;
import com.example.backend.enums.UserRole;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void createUserRejectsDuplicateEmail() {
        when(userRepository.existsByEmailIgnoreCase("test@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.create("test@example.com", "hash", UserRole.STUDENT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void createUserNormalizesEmail() {
        when(userRepository.existsByEmailIgnoreCase(" Test@Example.com ")).thenReturn(false);
        when(passwordEncoder.encode("hash")).thenReturn("encoded-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.create(" Test@Example.com ", "hash", UserRole.STUDENT);

        assertThat(result.getEmail()).isEqualTo("test@example.com");
        assertThat(result.getRole()).isEqualTo(UserRole.STUDENT);
        assertThat(result.getPasswordHash()).isEqualTo("encoded-hash");
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void setActiveUpdatesUser() {
        User user = User.builder().id(1L).active(true).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.setActive(1L, false);

        assertThat(result.isActive()).isFalse();
    }
}
