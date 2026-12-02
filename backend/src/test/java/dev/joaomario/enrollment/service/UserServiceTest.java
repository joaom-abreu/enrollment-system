package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.model.Professor;
import dev.joaomario.enrollment.model.Role;
import dev.joaomario.enrollment.model.Secretary;
import dev.joaomario.enrollment.model.Student;
import dev.joaomario.enrollment.model.User;
import dev.joaomario.enrollment.repository.ProfessorRepository;
import dev.joaomario.enrollment.repository.SecretaryRepository;
import dev.joaomario.enrollment.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final Instant NOW = Instant.parse("2027-02-03T13:30:00Z");

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ProfessorRepository professorRepository;

    @Mock
    private SecretaryRepository secretaryRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void findsStudentInStudentsCollection() {
        Student student = new Student("aluno.maria", "hash", "Maria", NOW, "2027001", "course-1");
        when(studentRepository.findByUsername("aluno.maria")).thenReturn(Optional.of(student));

        Optional<User> user = userService.findByUsername("aluno.maria");

        assertThat(user).containsSame(student);
        assertThat(user.get().getRole()).isEqualTo(Role.STUDENT);
    }

    @Test
    void findsProfessorWhenNotInStudentsCollection() {
        Professor professor = new Professor("prof.ana", "hash", "Ana", NOW);
        when(studentRepository.findByUsername("prof.ana")).thenReturn(Optional.empty());
        when(professorRepository.findByUsername("prof.ana")).thenReturn(Optional.of(professor));

        assertThat(userService.findByUsername("prof.ana")).containsSame(professor);
    }

    @Test
    void findsSecretaryWhenNotInStudentsOrProfessorsCollections() {
        Secretary secretary = new Secretary("secretaria", "hash", "Secretaria Acadêmica", NOW);
        when(studentRepository.findByUsername("secretaria")).thenReturn(Optional.empty());
        when(professorRepository.findByUsername("secretaria")).thenReturn(Optional.empty());
        when(secretaryRepository.findByUsername("secretaria")).thenReturn(Optional.of(secretary));

        assertThat(userService.findByUsername("secretaria")).containsSame(secretary);
    }

    @Test
    void returnsEmptyWhenUsernameIsInNoCollection() {
        when(studentRepository.findByUsername("ninguem")).thenReturn(Optional.empty());
        when(professorRepository.findByUsername("ninguem")).thenReturn(Optional.empty());
        when(secretaryRepository.findByUsername("ninguem")).thenReturn(Optional.empty());

        assertThat(userService.findByUsername("ninguem")).isEmpty();
    }

    @Test
    void usernameIsTakenWhenAnyCollectionHasIt() {
        when(studentRepository.existsByUsername("prof.ana")).thenReturn(false);
        when(professorRepository.existsByUsername("prof.ana")).thenReturn(true);

        assertThat(userService.isUsernameTaken("prof.ana")).isTrue();
    }

    @Test
    void usernameIsFreeWhenNoCollectionHasIt() {
        assertThat(userService.isUsernameTaken("novo.usuario")).isFalse();
    }
}
