package dev.joaomario.enrollment.config;

import dev.joaomario.enrollment.model.Course;
import dev.joaomario.enrollment.model.Discipline;
import dev.joaomario.enrollment.model.Secretary;
import dev.joaomario.enrollment.repository.CourseRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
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
import java.util.List;

@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String SECRETARY_USERNAME = "secretaria";
    private static final String SECRETARY_NAME = "Secretaria Acadêmica";
    private static final String SOFTWARE_ENGINEERING = "Engenharia de Software";
    private static final String COMPUTER_SCIENCE = "Ciência da Computação";
    private static final int DEMO_COURSE_CREDITS = 240;
    private static final List<DemoDiscipline> DEMO_DISCIPLINES = List.of(
            new DemoDiscipline("ES-101", "Algoritmos e Estruturas de Dados", 4),
            new DemoDiscipline("ES-102", "Fundamentos de Engenharia de Software", 4),
            new DemoDiscipline("ES-201", "Programação Modular", 4),
            new DemoDiscipline("ES-202", "Banco de Dados", 4),
            new DemoDiscipline("ES-203", "Desenvolvimento e Integração de Aplicações Web", 4),
            new DemoDiscipline("ES-204", "Engenharia de Requisitos", 2),
            new DemoDiscipline("ES-301", "Arquitetura de Software", 4),
            new DemoDiscipline("ES-302", "Teste de Software", 2)
    );

    private final SecretaryRepository secretaryRepository;
    private final CourseRepository courseRepository;
    private final DisciplineRepository disciplineRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final String secretaryPassword;
    private final boolean demoDataEnabled;

    public DataSeeder(SecretaryRepository secretaryRepository, CourseRepository courseRepository,
                      DisciplineRepository disciplineRepository, PasswordEncoder passwordEncoder, Clock clock,
                      @Value("${app.seed.secretary-password}") String secretaryPassword,
                      @Value("${app.seed.demo-data}") boolean demoDataEnabled) {
        this.secretaryRepository = secretaryRepository;
        this.courseRepository = courseRepository;
        this.disciplineRepository = disciplineRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.secretaryPassword = secretaryPassword;
        this.demoDataEnabled = demoDataEnabled;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedSecretary();
        if (demoDataEnabled) {
            seedDemoCourses();
        }
    }

    private void seedSecretary() {
        if (secretaryRepository.existsByUsername(SECRETARY_USERNAME)) {
            return;
        }
        String passwordHash = passwordEncoder.encode(secretaryPassword);
        secretaryRepository.save(new Secretary(SECRETARY_USERNAME, passwordHash, SECRETARY_NAME, Instant.now(clock)));
        log.info("Conta inicial da secretaria criada com o usuário '{}'.", SECRETARY_USERNAME);
    }

    private void seedDemoCourses() {
        Course softwareEngineering = findOrCreateCourse(SOFTWARE_ENGINEERING);
        findOrCreateCourse(COMPUTER_SCIENCE);
        for (DemoDiscipline demo : DEMO_DISCIPLINES) {
            if (!disciplineRepository.existsByCode(demo.code())) {
                disciplineRepository.save(
                        new Discipline(demo.code(), demo.name(), demo.credits(), softwareEngineering.getId()));
                log.info("Disciplina de demonstração criada: {}.", demo.code());
            }
        }
    }

    private Course findOrCreateCourse(String name) {
        return courseRepository.findByName(name).orElseGet(() -> {
            log.info("Curso de demonstração criado: {}.", name);
            return courseRepository.save(new Course(name, DEMO_COURSE_CREDITS));
        });
    }

    private record DemoDiscipline(String code, String name, int credits) {
    }
}
