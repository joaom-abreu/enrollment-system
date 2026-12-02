package dev.joaomario.enrollment.config;

import dev.joaomario.enrollment.model.Role;
import dev.joaomario.enrollment.model.Secretary;
import dev.joaomario.enrollment.repository.SecretaryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    private static final Instant NOW = Instant.parse("2027-02-03T13:30:00Z");

    @Mock
    private SecretaryRepository secretaryRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private DataSeeder dataSeeder;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW, ZoneId.of("America/Sao_Paulo"));
        dataSeeder = new DataSeeder(secretaryRepository, passwordEncoder, fixedClock, "senha-inicial");
    }

    @Test
    void createsSecretaryWithHashedPasswordWhenItDoesNotExist() {
        when(secretaryRepository.existsByUsername("secretaria")).thenReturn(false);
        when(passwordEncoder.encode("senha-inicial")).thenReturn("hash-bcrypt");

        dataSeeder.run(null);

        ArgumentCaptor<Secretary> saved = ArgumentCaptor.forClass(Secretary.class);
        verify(secretaryRepository).save(saved.capture());
        assertThat(saved.getValue().getUsername()).isEqualTo("secretaria");
        assertThat(saved.getValue().getName()).isEqualTo("Secretaria Acadêmica");
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("hash-bcrypt");
        assertThat(saved.getValue().getRole()).isEqualTo(Role.SECRETARY);
        assertThat(saved.getValue().getCreatedAt()).isEqualTo(NOW);
    }

    @Test
    void doesNothingWhenSecretaryAlreadyExists() {
        when(secretaryRepository.existsByUsername("secretaria")).thenReturn(true);

        dataSeeder.run(null);

        verify(secretaryRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }
}
