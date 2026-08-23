package com.example.backend.services;

import com.example.backend.dtos.AuthDtos.LoginResponse;
import com.example.backend.entities.User;
import com.example.backend.exceptions.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponse login(String email, String password) {
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!user.isActive() || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        return new LoginResponse(jwtService.createToken(user), "Bearer", jwtService.getExpirationSeconds(),
                user.getId(), user.getEmail(), user.getRole());
    }

    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userService.getById(userId);
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new UnauthorizedException("Current password is incorrect");
        }
        userService.changePassword(user, newPassword);
    }
}
