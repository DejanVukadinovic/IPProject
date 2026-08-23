package com.example.backend.controllers;

import com.example.backend.dtos.AuthDtos.*;
import com.example.backend.services.AuthService;
import com.example.backend.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final UserService userService;
    @PostMapping("/login") public LoginResponse login(@Valid @RequestBody LoginRequest request) { return authService.login(request.email(), request.password()); }
    @GetMapping("/me") public CurrentUserResponse me(Authentication authentication) {
        var user = userService.getById((Long) authentication.getPrincipal());
        return new CurrentUserResponse(user.getId(), user.getEmail(), user.getRole());
    }
    @PostMapping("/change-password") public void changePassword(Authentication authentication, @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword((Long) authentication.getPrincipal(), request.currentPassword(), request.newPassword());
    }
}
