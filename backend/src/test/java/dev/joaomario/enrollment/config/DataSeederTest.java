package dev.joaomario.enrollment.config;

import dev.joaomario.enrollment.model.Course;
import dev.joaomario.enrollment.model.Discipline;
import dev.joaomario.enrollment.model.Professor;
import dev.joaomario.enrollment.model.Role;
import dev.joaomario.enrollment.model.Secretary;
import dev.joaomario.enrollment.model.Student;
import dev.joaomario.enrollment.repository.CourseRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
import dev.joaomario.enrollment.repository.ProfessorRepository;
import dev.joaomario.enrollment.repository.SecretaryRepository;
import dev.joaomario.enrollment.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    private static final Instant NOW = Instant.parse("2027-02-03T13:30:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(NOW, ZoneId.of("America/Sao_Paulo"));

    @Mock
    private SecretaryRepository secretaryRepository;

    @Mock
    private ProfessorRepository professorRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private DisciplineRepository disciplineRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private DataSeeder seeder(boolean demoData, String demoPassword) {
        SeedProperties properties = new SeedProperties("senha-inicial", demoData, demoPassword);
        return new DataSeeder(secretaryRepository, professorRepository, studentRepository, courseRepository,
                disciplineRepository, passwordEncoder, FIXED_CLOCK, properties);
    }

    private void demoDataDoesNotExistYet() {
        when(secretaryRepository.existsByUsername("secretaria")).thenReturn(true);
        when(courseRepository.findByName(anyString())).thenReturn(Optional.empty());
        when(courseRepository.save(any(Course.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(disciplineRepository.existsByCode(anyString())).thenReturn(false);
    }

    @Test
    void createsSecretaryWithHashedPasswordWhenItDoesNotExist() {
        when(secretaryRepository.existsByUsername("secretaria")).thenReturn(false);
        when(passwordEncoder.encode("senha-inicial")).thenReturn("hash-bcrypt");

        seeder(false, "").run(null);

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

        seeder(false, "").run(null);

        verify(secretaryRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void withoutDemoFlagDoesNotCreateDemoData() {
        when(secretaryRepository.existsByUsername("secretaria")).thenReturn(true);

        seeder(false, "senha-demo").run(null);

        verify(courseRepository, never()).save(any());
        verify(disciplineRepository, never()).save(any());
        verify(professorRepository, never()).save(any());
        verify(studentRepository, never()).save(any());
    }

    @Test
    void withDemoFlagCreatesCoursesDisciplinesProfessorsAndStudents() {
        demoDataDoesNotExistYet();
        when(professorRepository.existsByUsername(anyString())).thenReturn(false);
        when(studentRepository.existsByUsername(anyString())).thenReturn(false);
        when(passwordEncoder.encode("senha-demo")).thenReturn("hash-demo");

        seeder(true, "senha-demo").run(null);

        verify(courseRepository, times(2)).save(any(Course.class));
        ArgumentCaptor<Discipline> disciplines = ArgumentCaptor.forClass(Discipline.class);
        verify(disciplineRepository, times(8)).save(disciplines.capture());
        assertThat(disciplines.getAllValues()).allMatch(discipline -> discipline.getCode().startsWith("ES-"));
        ArgumentCaptor<Professor> professors = ArgumentCaptor.forClass(Professor.class);
        verify(professorRepository, times(3)).save(professors.capture());
        assertThat(professors.getAllValues()).allMatch(professor -> professor.getUsername().startsWith("prof.")
                && professor.getPasswordHash().equals("hash-demo"));
        ArgumentCaptor<Student> students = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository, times(5)).save(students.capture());
        assertThat(students.getAllValues()).allMatch(student -> student.getUsername().startsWith("aluno.")
                && student.getPasswordHash().equals("hash-demo"));
    }

    @Test
    void withDemoFlagButNoDemoPasswordSkipsProfessorsAndStudents() {
        demoDataDoesNotExistYet();

        seeder(true, "").run(null);

        verify(professorRepository, never()).save(any());
        verify(studentRepository, never()).save(any());
    }

    @Test
    void withDemoFlagSkipsWhatAlreadyExists() {
        when(secretaryRepository.existsByUsername("secretaria")).thenReturn(true);
        when(courseRepository.findByName(anyString())).thenReturn(Optional.of(new Course("Existente", 240)));
        when(disciplineRepository.existsByCode(anyString())).thenReturn(true);
        when(professorRepository.existsByUsername(anyString())).thenReturn(true);
        when(studentRepository.existsByUsername(anyString())).thenReturn(true);

        seeder(true, "senha-demo").run(null);

        verify(courseRepository, never()).save(any());
        verify(disciplineRepository, never()).save(any());
        verify(professorRepository, never()).save(any());
        verify(studentRepository, never()).save(any());
    }
}
