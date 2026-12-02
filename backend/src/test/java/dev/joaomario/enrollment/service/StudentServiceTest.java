package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.student.StudentCreateRequest;
import dev.joaomario.enrollment.dto.student.StudentResponse;
import dev.joaomario.enrollment.dto.student.StudentUpdateRequest;
import dev.joaomario.enrollment.exception.BusinessRuleException;
import dev.joaomario.enrollment.exception.NotFoundException;
import dev.joaomario.enrollment.model.Course;
import dev.joaomario.enrollment.model.Student;
import dev.joaomario.enrollment.repository.CourseRepository;
import dev.joaomario.enrollment.repository.EnrollmentRepository;
import dev.joaomario.enrollment.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.RecordComponent;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    private static final Instant NOW = Instant.parse("2027-02-03T13:30:00Z");

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW, ZoneId.of("America/Sao_Paulo"));
        studentService = new StudentService(studentRepository, courseRepository, enrollmentRepository, userService,
                passwordEncoder, fixedClock);
    }

    private Course softwareEngineering() {
        Course course = new Course("Engenharia de Software", 240);
        ReflectionTestUtils.setField(course, "id", "course-1");
        return course;
    }

    private StudentCreateRequest newStudent(String username, String registrationNumber, String courseId) {
        return new StudentCreateRequest(username, "senha-forte", "Maria Fernandes", registrationNumber, courseId);
    }

    @Test
    void createsStudentWithHashedPasswordAndCourseName() {
        when(userService.isUsernameTaken("aluno.maria")).thenReturn(false);
        when(studentRepository.existsByRegistrationNumber("2027001")).thenReturn(false);
        when(courseRepository.findById("course-1")).thenReturn(Optional.of(softwareEngineering()));
        when(passwordEncoder.encode("senha-forte")).thenReturn("hash-bcrypt");
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentResponse response = studentService.create(newStudent("aluno.maria", "2027001", "course-1"));

        assertThat(response.username()).isEqualTo("aluno.maria");
        assertThat(response.courseName()).isEqualTo("Engenharia de Software");
        verify(studentRepository).save(argThat(student ->
                student.getPasswordHash().equals("hash-bcrypt") && student.getCreatedAt().equals(NOW)));
    }

    @Test
    void rejectsUsernameAlreadyUsedByAProfessor() {
        when(userService.isUsernameTaken("prof.ana")).thenReturn(true);

        assertThatThrownBy(() -> studentService.create(newStudent("prof.ana", "2027009", "course-1")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Este nome de usuário já está em uso.")
                .extracting("field").isEqualTo("username");
        verify(studentRepository, never()).save(any());
    }

    @Test
    void rejectsDuplicateRegistrationNumber() {
        when(userService.isUsernameTaken("aluno.novo")).thenReturn(false);
        when(studentRepository.existsByRegistrationNumber("2027001")).thenReturn(true);

        assertThatThrownBy(() -> studentService.create(newStudent("aluno.novo", "2027001", "course-1")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Já existe um aluno com este número de matrícula.")
                .extracting("field").isEqualTo("registrationNumber");
    }

    @Test
    void rejectsUnknownCourse() {
        when(userService.isUsernameTaken("aluno.novo")).thenReturn(false);
        when(studentRepository.existsByRegistrationNumber("2027009")).thenReturn(false);
        when(courseRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.create(newStudent("aluno.novo", "2027009", "missing")))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Curso não encontrado.");
    }

    @Test
    void blankPasswordOnUpdateKeepsTheOldHash() {
        Student student = new Student("aluno.maria", "hash-antigo", "Maria", NOW, "2027001", "course-1");
        when(studentRepository.findById("student-1")).thenReturn(Optional.of(student));
        when(courseRepository.findById("course-1")).thenReturn(Optional.of(softwareEngineering()));
        when(studentRepository.save(student)).thenReturn(student);

        studentService.update("student-1", new StudentUpdateRequest("", "Maria Fernandes", "2027001", "course-1"));

        assertThat(student.getPasswordHash()).isEqualTo("hash-antigo");
        assertThat(student.getName()).isEqualTo("Maria Fernandes");
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void filledPasswordOnUpdateReplacesTheHash() {
        Student student = new Student("aluno.maria", "hash-antigo", "Maria", NOW, "2027001", "course-1");
        when(studentRepository.findById("student-1")).thenReturn(Optional.of(student));
        when(courseRepository.findById("course-1")).thenReturn(Optional.of(softwareEngineering()));
        when(passwordEncoder.encode("nova-senha-123")).thenReturn("hash-novo");
        when(studentRepository.save(student)).thenReturn(student);

        studentService.update("student-1",
                new StudentUpdateRequest("nova-senha-123", "Maria", "2027001", "course-1"));

        assertThat(student.getPasswordHash()).isEqualTo("hash-novo");
    }

    @Test
    void rejectsDeletingStudentWithEnrollments() {
        Student student = new Student("aluno.maria", "hash", "Maria", NOW, "2027001", "course-1");
        when(studentRepository.findById("student-1")).thenReturn(Optional.of(student));
        when(enrollmentRepository.existsByStudentId("student-1")).thenReturn(true);

        assertThatThrownBy(() -> studentService.delete("student-1"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Não é possível excluir um aluno com matrículas.");
        verify(studentRepository, never()).delete(any());
    }

    @Test
    void responseHasNoPasswordField() {
        assertThat(Arrays.stream(StudentResponse.class.getRecordComponents()).map(RecordComponent::getName))
                .noneMatch(name -> name.toLowerCase().contains("password"));
    }
}
