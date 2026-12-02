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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private static final String NOT_FOUND_MESSAGE = "Aluno não encontrado.";
    private static final String COURSE_NOT_FOUND_MESSAGE = "Curso não encontrado.";
    private static final String USERNAME_TAKEN_MESSAGE = "Este nome de usuário já está em uso.";
    private static final String REGISTRATION_TAKEN_MESSAGE = "Já existe um aluno com este número de matrícula.";
    private static final String HAS_ENROLLMENTS_MESSAGE = "Não é possível excluir um aluno com matrículas.";
    private static final String USERNAME_FIELD = "username";
    private static final String REGISTRATION_FIELD = "registrationNumber";

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public StudentService(StudentRepository studentRepository, CourseRepository courseRepository,
                          EnrollmentRepository enrollmentRepository, UserService userService,
                          PasswordEncoder passwordEncoder, Clock clock) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    public List<StudentResponse> list(String search) {
        List<Student> students = search == null || search.isBlank()
                ? studentRepository.findAllByOrderByNameAsc()
                : studentRepository.findByNameContainingIgnoreCaseOrRegistrationNumberContainingOrderByNameAsc(
                        search.trim(), search.trim());
        Map<String, String> courseNames = courseRepository.findAll().stream()
                .collect(Collectors.toMap(Course::getId, Course::getName));
        return students.stream()
                .map(student -> toResponse(student, courseNames.get(student.getCourseId())))
                .toList();
    }

    public StudentResponse create(StudentCreateRequest request) {
        if (userService.isUsernameTaken(request.username())) {
            throw new BusinessRuleException(USERNAME_TAKEN_MESSAGE, USERNAME_FIELD);
        }
        ensureRegistrationNumberIsFree(request.registrationNumber());
        Course course = findCourse(request.courseId());
        Student student = new Student(request.username(), passwordEncoder.encode(request.password()),
                request.name().trim(), Instant.now(clock), request.registrationNumber(), course.getId());
        return toResponse(studentRepository.save(student), course.getName());
    }

    public StudentResponse update(String id, StudentUpdateRequest request) {
        Student student = findStudent(id);
        if (!request.registrationNumber().equals(student.getRegistrationNumber())) {
            ensureRegistrationNumberIsFree(request.registrationNumber());
        }
        Course course = findCourse(request.courseId());
        student.setName(request.name().trim());
        student.setRegistrationNumber(request.registrationNumber());
        student.setCourseId(course.getId());
        if (request.password() != null && !request.password().isBlank()) {
            student.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return toResponse(studentRepository.save(student), course.getName());
    }

    public void delete(String id) {
        Student student = findStudent(id);
        if (enrollmentRepository.existsByStudentId(id)) {
            throw new BusinessRuleException(HAS_ENROLLMENTS_MESSAGE);
        }
        studentRepository.delete(student);
    }

    private Student findStudent(String id) {
        return studentRepository.findById(id).orElseThrow(() -> new NotFoundException(NOT_FOUND_MESSAGE));
    }

    private Course findCourse(String courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException(COURSE_NOT_FOUND_MESSAGE));
    }

    private void ensureRegistrationNumberIsFree(String registrationNumber) {
        if (studentRepository.existsByRegistrationNumber(registrationNumber)) {
            throw new BusinessRuleException(REGISTRATION_TAKEN_MESSAGE, REGISTRATION_FIELD);
        }
    }

    private StudentResponse toResponse(Student student, String courseName) {
        return new StudentResponse(student.getId(), student.getUsername(), student.getName(),
                student.getRegistrationNumber(), student.getCourseId(), courseName);
    }
}
