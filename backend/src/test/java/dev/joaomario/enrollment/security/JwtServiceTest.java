package dev.joaomario.enrollment.security;

import dev.joaomario.enrollment.model.Secretary;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "dGVzdC1zZWNyZXQtd2l0aC1hdC1sZWFzdC0zMi1ieXRlcyE=";
    private static final long EXPIRATION_MINUTES = 120;
    private static final Instant NOW = Instant.parse("2027-02-03T13:30:00Z");
    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

    private final JwtService jwtService = new JwtService(SECRET, EXPIRATION_MINUTES, Clock.fixed(NOW, ZONE));
    private final Secretary secretary = new Secretary("secretaria", "hash", "Secretaria Acadêmica", NOW);

    @Test
    void generatedTokenReturnsTheUsernameWhenRead() {
        String token = jwtService.generateToken(secretary);

        assertThat(jwtService.extractUsername(token)).isEqualTo("secretaria");
    }

    @Test
    void tamperedTokenIsRejected() {
        String[] parts = jwtService.generateToken(secretary).split("\\.");
        String fakePayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"aluno.maria\",\"role\":\"SECRETARY\"}".getBytes(StandardCharsets.UTF_8));
        String tamperedToken = parts[0] + "." + fakePayload + "." + parts[2];

        assertThatThrownBy(() -> jwtService.extractUsername(tamperedToken)).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenIsRejectedAfterExpiration() {
        String token = jwtService.generateToken(secretary);
        Clock threeHoursLater = Clock.fixed(NOW.plus(Duration.ofHours(3)), ZONE);
        JwtService laterJwtService = new JwtService(SECRET, EXPIRATION_MINUTES, threeHoursLater);

        assertThatThrownBy(() -> laterJwtService.extractUsername(token)).isInstanceOf(ExpiredJwtException.class);
    }
}
