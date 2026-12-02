package dev.joaomario.enrollment.config;

import dev.joaomario.enrollment.model.Secretary;
import dev.joaomario.enrollment.repository.SecretaryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String SECRETARY_USERNAME = "secretaria";
    private static final String SECRETARY_NAME = "Secretaria Acadêmica";

    private final SecretaryRepository secretaryRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final String secretaryPassword;

    public DataSeeder(SecretaryRepository secretaryRepository, PasswordEncoder passwordEncoder, Clock clock,
                      @Value("${app.seed.secretary-password}") String secretaryPassword) {
        this.secretaryRepository = secretaryRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.secretaryPassword = secretaryPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedSecretary();
    }

    private void seedSecretary() {
        if (secretaryRepository.existsByUsername(SECRETARY_USERNAME)) {
            return;
        }
        String passwordHash = passwordEncoder.encode(secretaryPassword);
        secretaryRepository.save(new Secretary(SECRETARY_USERNAME, passwordHash, SECRETARY_NAME, Instant.now(clock)));
        log.info("Conta inicial da secretaria criada com o usuário '{}'.", SECRETARY_USERNAME);
    }
}
