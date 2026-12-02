package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.auth.LoginRequest;
import dev.joaomario.enrollment.dto.auth.LoginResponse;
import dev.joaomario.enrollment.dto.auth.UserSummaryResponse;
import dev.joaomario.enrollment.exception.InvalidCredentialsException;
import dev.joaomario.enrollment.model.User;
import dev.joaomario.enrollment.security.CurrentUserProvider;
import dev.joaomario.enrollment.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentUserProvider currentUserProvider;

    public AuthService(UserService userService, PasswordEncoder passwordEncoder, JwtService jwtService,
                       CurrentUserProvider currentUserProvider) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.currentUserProvider = currentUserProvider;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userService.findByUsername(request.username())
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return new LoginResponse(jwtService.generateToken(user), toSummary(user));
    }

    public UserSummaryResponse getCurrentUser() {
        return toSummary(currentUserProvider.getCurrentUser());
    }

    private UserSummaryResponse toSummary(User user) {
        return new UserSummaryResponse(user.getId(), user.getUsername(), user.getName(), user.getRole());
    }
}
