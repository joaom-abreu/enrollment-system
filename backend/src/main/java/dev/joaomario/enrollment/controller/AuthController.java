package dev.joaomario.enrollment.controller;

import dev.joaomario.enrollment.dto.auth.LoginRequest;
import dev.joaomario.enrollment.dto.auth.LoginResponse;
import dev.joaomario.enrollment.dto.auth.UserSummaryResponse;
import dev.joaomario.enrollment.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserSummaryResponse me() {
        return authService.getCurrentUser();
    }
}
