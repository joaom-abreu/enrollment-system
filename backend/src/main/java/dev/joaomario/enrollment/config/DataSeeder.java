package dev.joaomario.enrollment.config;

import dev.joaomario.enrollment.model.Course;
import dev.joaomario.enrollment.model.Curriculum;
import dev.joaomario.enrollment.model.Discipline;
import dev.joaomario.enrollment.model.EnrollmentPeriod;
import dev.joaomario.enrollment.model.Professor;
import dev.joaomario.enrollment.model.Secretary;
import dev.joaomario.enrollment.model.Student;
import dev.joaomario.enrollment.repository.CourseRepository;
import dev.joaomario.enrollment.repository.CurriculumRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
import dev.joaomario.enrollment.repository.ProfessorRepository;
import dev.joaomario.enrollment.repository.SecretaryRepository;
import dev.joaomario.enrollment.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@EnableConfigurationProperties(SeedProperties.class)
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String SECRETARY_USERNAME = "secretaria";
    private static final String SECRETARY_NAME = "Secretaria Acadêmica";
    private static final String SOFTWARE_ENGINEERING = "Engenharia de Software";
    private static final String COMPUTER_SCIENCE = "Ciência da Computação";
    private static final int DEMO_COURSE_CREDITS = 240;
    private static final int DEMO_PERIOD_DAYS = 14;
    private static final int LAST_MONTH_OF_FIRST_HALF = 6;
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
    private static final List<DemoProfessor> DEMO_PROFESSORS = List.of(
            new DemoProfessor("prof.ana", "Ana Ribeiro"),
            new DemoProfessor("prof.bruno", "Bruno Carvalho"),
            new DemoProfessor("prof.carla", "Carla Nogueira")
    );
    private static final List<DemoStudent> DEMO_STUDENTS = List.of(
            new DemoStudent("aluno.maria", "Maria Fernandes", "2027001"),
            new DemoStudent("aluno.pedro", "Pedro Antunes", "2027002"),
            new DemoStudent("aluno.julia", "Júlia Moreira", "2027003"),
            new DemoStudent("aluno.lucas", "Lucas Barbosa", "2027004"),
            new DemoStudent("aluno.sofia", "Sofia Teixeira", "2027005")
    );

    private final SecretaryRepository secretaryRepository;
    private final ProfessorRepository professorRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final DisciplineRepository disciplineRepository;
    private final CurriculumRepository curriculumRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final SeedProperties seedProperties;

    public DataSeeder(SecretaryRepository secretaryRepository, ProfessorRepository professorRepository,
                      StudentRepository studentRepository, CourseRepository courseRepository,
                      DisciplineRepository disciplineRepository, CurriculumRepository curriculumRepository,
                      PasswordEncoder passwordEncoder, Clock clock, SeedProperties seedProperties) {
        this.secretaryRepository = secretaryRepository;
        this.professorRepository = professorRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.disciplineRepository = disciplineRepository;
        this.curriculumRepository = curriculumRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.seedProperties = seedProperties;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedSecretary();
        if (!seedProperties.demoData()) {
            return;
        }
        Course softwareEngineering = seedDemoCourses();
        if (seedProperties.demoPassword() == null || seedProperties.demoPassword().isBlank()) {
            log.warn("SEED_DEMO_PASSWORD não definida: professores e alunos de demonstração não foram criados.");
            return;
        }
        seedDemoUsers(softwareEngineering);
        seedDemoCurriculum();
    }

    private void seedSecretary() {
        if (secretaryRepository.existsByUsername(SECRETARY_USERNAME)) {
            return;
        }
        String passwordHash = passwordEncoder.encode(seedProperties.secretaryPassword());
        secretaryRepository.save(new Secretary(SECRETARY_USERNAME, passwordHash, SECRETARY_NAME, Instant.now(clock)));
        log.info("Conta inicial da secretaria criada com o usuário '{}'.", SECRETARY_USERNAME);
    }

    private Course seedDemoCourses() {
        Course softwareEngineering = findOrCreateCourse(SOFTWARE_ENGINEERING);
        findOrCreateCourse(COMPUTER_SCIENCE);
        for (DemoDiscipline demo : DEMO_DISCIPLINES) {
            if (!disciplineRepository.existsByCode(demo.code())) {
                disciplineRepository.save(
                        new Discipline(demo.code(), demo.name(), demo.credits(), softwareEngineering.getId()));
                log.info("Disciplina de demonstração criada: {}.", demo.code());
            }
        }
        return softwareEngineering;
    }

    private Course findOrCreateCourse(String name) {
        return courseRepository.findByName(name).orElseGet(() -> {
            log.info("Curso de demonstração criado: {}.", name);
            return courseRepository.save(new Course(name, DEMO_COURSE_CREDITS));
        });
    }

    private void seedDemoUsers(Course course) {
        String passwordHash = passwordEncoder.encode(seedProperties.demoPassword());
        Instant now = Instant.now(clock);
        for (DemoProfessor demo : DEMO_PROFESSORS) {
            if (!professorRepository.existsByUsername(demo.username())) {
                professorRepository.save(new Professor(demo.username(), passwordHash, demo.name(), now));
                log.info("Professor de demonstração criado: {}.", demo.username());
            }
        }
        for (DemoStudent demo : DEMO_STUDENTS) {
            if (!studentRepository.existsByUsername(demo.username())) {
                studentRepository.save(new Student(demo.username(), passwordHash, demo.name(), now,
                        demo.registrationNumber(), course.getId()));
                log.info("Aluno de demonstração criado: {}.", demo.username());
            }
        }
    }

    private void seedDemoCurriculum() {
        LocalDate today = LocalDate.now(clock);
        String semester = nextSemester(today);
        if (curriculumRepository.existsBySemester(semester)) {
            return;
        }
        List<Professor> professors = DEMO_PROFESSORS.stream()
                .map(demo -> professorRepository.findByUsername(demo.username()))
                .flatMap(Optional::stream)
                .toList();
        List<Discipline> disciplines = DEMO_DISCIPLINES.stream()
                .map(demo -> disciplineRepository.findByCode(demo.code()))
                .flatMap(Optional::stream)
                .toList();
        if (professors.isEmpty()) {
            return;
        }
        EnrollmentPeriod period = new EnrollmentPeriod(today, today.plusDays(DEMO_PERIOD_DAYS));
        Curriculum curriculum = new Curriculum(semester, period, Instant.now(clock));
        for (int index = 0; index < disciplines.size(); index++) {
            Professor professor = professors.get(index % professors.size());
            curriculum.addOffering(disciplines.get(index).getId(), professor.getId());
        }
        curriculumRepository.save(curriculum);
        log.info("Currículo de demonstração criado: {}, com {} ofertas.", semester, disciplines.size());
    }

    private static String nextSemester(LocalDate today) {
        if (today.getMonthValue() <= LAST_MONTH_OF_FIRST_HALF) {
            return today.getYear() + "/2";
        }
        return (today.getYear() + 1) + "/1";
    }

    private record DemoDiscipline(String code, String name, int credits) {
    }

    private record DemoProfessor(String username, String name) {
    }

    private record DemoStudent(String username, String name, String registrationNumber) {
    }
}
