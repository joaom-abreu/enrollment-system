package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.auth.LoginRequest;
import dev.joaomario.enrollment.dto.auth.LoginResponse;
import dev.joaomario.enrollment.exception.InvalidCredentialsException;
import dev.joaomario.enrollment.model.Role;
import dev.joaomario.enrollment.model.Secretary;
import dev.joaomario.enrollment.security.CurrentUserProvider;
import dev.joaomario.enrollment.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private AuthService authService;

    private final Secretary secretary = new Secretary("secretaria", "hash", "Secretaria Acadêmica",
            Instant.parse("2027-02-03T13:30:00Z"));

    @Test
    void loginWithCorrectPasswordReturnsTokenAndUserSummary() {
        when(userService.findByUsername("secretaria")).thenReturn(Optional.of(secretary));
        when(passwordEncoder.matches("senha-certa", "hash")).thenReturn(true);
        when(jwtService.generateToken(secretary)).thenReturn("token");

        LoginResponse response = authService.login(new LoginRequest("secretaria", "senha-certa"));

        assertThat(response.token()).isEqualTo("token");
        assertThat(response.user().username()).isEqualTo("secretaria");
        assertThat(response.user().name()).isEqualTo("Secretaria Acadêmica");
        assertThat(response.user().role()).isEqualTo(Role.SECRETARY);
    }

    @Test
    void loginWithWrongPasswordThrowsInvalidCredentials() {
        when(userService.findByUsername("secretaria")).thenReturn(Optional.of(secretary));
        when(passwordEncoder.matches("senha-errada", "hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("secretaria", "senha-errada")))
                .isInstanceOf(InvalidCredentialsException.class);
        verifyNoInteractions(jwtService);
    }

    @Test
    void loginWithUnknownUserThrowsInvalidCredentials() {
        when(userService.findByUsername("ninguem")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("ninguem", "qualquer")))
                .isInstanceOf(InvalidCredentialsException.class);
        verifyNoInteractions(passwordEncoder, jwtService);
    }
}
