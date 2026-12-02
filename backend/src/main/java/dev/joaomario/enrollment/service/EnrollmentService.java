package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.enrollment.EnrolledDisciplineResponse;
import dev.joaomario.enrollment.dto.enrollment.EnrollmentRequest;
import dev.joaomario.enrollment.dto.enrollment.EnrollmentResponse;
import dev.joaomario.enrollment.dto.roster.RosterEntryResponse;
import dev.joaomario.enrollment.exception.BusinessRuleException;
import dev.joaomario.enrollment.exception.ForbiddenException;
import dev.joaomario.enrollment.exception.NotFoundException;
import dev.joaomario.enrollment.model.Course;
import dev.joaomario.enrollment.model.Curriculum;
import dev.joaomario.enrollment.model.Discipline;
import dev.joaomario.enrollment.model.Enrollment;
import dev.joaomario.enrollment.model.EnrollmentStatus;
import dev.joaomario.enrollment.model.EnrollmentType;
import dev.joaomario.enrollment.model.Offering;
import dev.joaomario.enrollment.model.Role;
import dev.joaomario.enrollment.model.Student;
import dev.joaomario.enrollment.model.User;
import dev.joaomario.enrollment.repository.CourseRepository;
import dev.joaomario.enrollment.repository.CurriculumRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
import dev.joaomario.enrollment.repository.EnrollmentRepository;
import dev.joaomario.enrollment.repository.StudentRepository;
import dev.joaomario.enrollment.security.CurrentUserProvider;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EnrollmentService {

    private static final String CURRICULUM_NOT_FOUND_MESSAGE = "Currículo não encontrado.";
    private static final String ENROLLMENT_NOT_FOUND_MESSAGE = "Matrícula não encontrada.";
    private static final String NOT_OFFERED_MESSAGE = "Esta disciplina não está ofertada neste semestre.";
    private static final String PERIOD_CLOSED_MESSAGE = "Período de matrículas fechado.";
    private static final String ALREADY_ENROLLED_MESSAGE = "Você já está matriculado nesta disciplina.";
    private static final String MANDATORY_LIMIT_MESSAGE =
            "Você já tem %d matrículas obrigatórias ativas neste semestre.";
    private static final String OPTIONAL_LIMIT_MESSAGE =
            "Você já tem %d matrículas optativas ativas neste semestre.";
    private static final String NO_VACANCY_MESSAGE = "Inscrições encerradas: a disciplina atingiu %d alunos.";
    private static final String NOT_OWNER_MESSAGE = "Você só pode cancelar as suas matrículas.";
    private static final String ROSTER_FORBIDDEN_MESSAGE = "Você não tem acesso a esta turma.";
    private static final List<EnrollmentStatus> ROSTER_STATUSES = List.of(EnrollmentStatus.ACTIVE,
            EnrollmentStatus.CONFIRMED, EnrollmentStatus.DISCIPLINE_CANCELLED);

    private final EnrollmentRepository enrollmentRepository;
    private final CurriculumRepository curriculumRepository;
    private final DisciplineRepository disciplineRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final CurrentUserProvider currentUserProvider;
    private final BillingNotifier billingNotifier;
    private final Clock clock;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, CurriculumRepository curriculumRepository,
                             DisciplineRepository disciplineRepository, StudentRepository studentRepository,
                             CourseRepository courseRepository, CurrentUserProvider currentUserProvider,
                             BillingNotifier billingNotifier, Clock clock) {
        this.enrollmentRepository = enrollmentRepository;
        this.curriculumRepository = curriculumRepository;
        this.disciplineRepository = disciplineRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.currentUserProvider = currentUserProvider;
        this.billingNotifier = billingNotifier;
        this.clock = clock;
    }

    public EnrollmentResponse enroll(EnrollmentRequest request) {
        String studentId = currentUserProvider.getCurrentUser().getId();
        Curriculum curriculum = findCurriculum(request.curriculumId());
        requireOpenPeriod(curriculum);
        Offering offering = curriculum.findOffering(request.disciplineId())
                .orElseThrow(() -> new NotFoundException(NOT_OFFERED_MESSAGE));
        requireNotEnrolledYet(studentId, curriculum.getId(), offering.getDisciplineId());
        requireBelowTypeLimit(studentId, curriculum.getId(), request.type());
        requireVacancy(curriculum.getId(), offering);
        Enrollment enrollment = enrollmentRepository.save(new Enrollment(studentId, curriculum.getId(),
                offering.getDisciplineId(), request.type(), Instant.now(clock)));
        billingNotifier.notifyEnrollmentChanged(studentId, curriculum);
        return toResponse(enrollment, curriculum, findDiscipline(offering.getDisciplineId()));
    }

    public List<EnrollmentResponse> listMine(String curriculumId) {
        String studentId = currentUserProvider.getCurrentUser().getId();
        List<Enrollment> enrollments = curriculumId == null
                ? enrollmentRepository.findByStudentId(studentId)
                : enrollmentRepository.findByStudentIdAndCurriculumId(studentId, curriculumId);
        Map<String, Curriculum> curricula = curriculumRepository
                .findAllById(enrollments.stream().map(Enrollment::getCurriculumId).distinct().toList()).stream()
                .collect(Collectors.toMap(Curriculum::getId, Function.identity()));
        Map<String, Discipline> disciplines = disciplineRepository
                .findAllById(enrollments.stream().map(Enrollment::getDisciplineId).distinct().toList()).stream()
                .collect(Collectors.toMap(Discipline::getId, Function.identity()));
        return enrollments.stream()
                .map(enrollment -> toResponse(enrollment, curricula.get(enrollment.getCurriculumId()),
                        disciplines.get(enrollment.getDisciplineId())))
                .sorted(Comparator.comparing(EnrollmentResponse::semester).reversed()
                        .thenComparing(response -> response.discipline().code()))
                .toList();
    }

    public EnrollmentResponse cancel(String id) {
        String studentId = currentUserProvider.getCurrentUser().getId();
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ENROLLMENT_NOT_FOUND_MESSAGE));
        if (!enrollment.belongsTo(studentId)) {
            throw new ForbiddenException(NOT_OWNER_MESSAGE);
        }
        Curriculum curriculum = findCurriculum(enrollment.getCurriculumId());
        requireOpenPeriod(curriculum);
        enrollment.cancel(Instant.now(clock));
        Enrollment cancelled = enrollmentRepository.save(enrollment);
        billingNotifier.notifyEnrollmentChanged(studentId, curriculum);
        return toResponse(cancelled, curriculum, findDiscipline(enrollment.getDisciplineId()));
    }

    public List<RosterEntryResponse> listRoster(String curriculumId, String disciplineId) {
        User user = currentUserProvider.getCurrentUser();
        Offering offering = findCurriculum(curriculumId).findOffering(disciplineId)
                .orElseThrow(() -> new NotFoundException(NOT_OFFERED_MESSAGE));
        if (!canSeeRoster(user, offering)) {
            throw new ForbiddenException(ROSTER_FORBIDDEN_MESSAGE);
        }
        List<Enrollment> enrollments = enrollmentRepository.findByCurriculumIdAndDisciplineIdAndStatusIn(curriculumId,
                disciplineId, ROSTER_STATUSES);
        Map<String, Student> students = studentRepository
                .findAllById(enrollments.stream().map(Enrollment::getStudentId).toList()).stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));
        Map<String, String> courseNames = courseRepository.findAll().stream()
                .collect(Collectors.toMap(Course::getId, Course::getName));
        return enrollments.stream()
                .map(enrollment -> toRosterEntry(enrollment, students.get(enrollment.getStudentId()), courseNames))
                .sorted(Comparator.comparing(RosterEntryResponse::name))
                .toList();
    }

    private boolean canSeeRoster(User user, Offering offering) {
        return user.getRole() == Role.SECRETARY
                || (user.getRole() == Role.PROFESSOR && offering.isTaughtBy(user.getId()));
    }

    private RosterEntryResponse toRosterEntry(Enrollment enrollment, Student student, Map<String, String> courseNames) {
        return new RosterEntryResponse(student.getId(), student.getName(), student.getRegistrationNumber(),
                courseNames.get(student.getCourseId()), enrollment.getType(), enrollment.getStatus());
    }

    private void requireOpenPeriod(Curriculum curriculum) {
        if (!curriculum.isEnrollmentOpen(LocalDate.now(clock))) {
            throw new BusinessRuleException(PERIOD_CLOSED_MESSAGE);
        }
    }

    private void requireNotEnrolledYet(String studentId, String curriculumId, String disciplineId) {
        if (enrollmentRepository.existsByStudentIdAndCurriculumIdAndDisciplineIdAndStatus(studentId, curriculumId,
                disciplineId, EnrollmentStatus.ACTIVE)) {
            throw new BusinessRuleException(ALREADY_ENROLLED_MESSAGE);
        }
    }

    private void requireBelowTypeLimit(String studentId, String curriculumId, EnrollmentType type) {
        long activeOfType = enrollmentRepository.countByStudentIdAndCurriculumIdAndTypeAndStatus(studentId,
                curriculumId, type, EnrollmentStatus.ACTIVE);
        if (activeOfType >= type.getMaxPerSemester()) {
            String message = type == EnrollmentType.MANDATORY ? MANDATORY_LIMIT_MESSAGE : OPTIONAL_LIMIT_MESSAGE;
            throw new BusinessRuleException(message.formatted(type.getMaxPerSemester()));
        }
    }

    private void requireVacancy(String curriculumId, Offering offering) {
        long activeEnrollments = enrollmentRepository.countByCurriculumIdAndDisciplineIdAndStatus(curriculumId,
                offering.getDisciplineId(), EnrollmentStatus.ACTIVE);
        if (!offering.hasVacancy(activeEnrollments)) {
            throw new BusinessRuleException(NO_VACANCY_MESSAGE.formatted(Offering.MAX_STUDENTS));
        }
    }

    private Curriculum findCurriculum(String id) {
        return curriculumRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(CURRICULUM_NOT_FOUND_MESSAGE));
    }

    private Discipline findDiscipline(String id) {
        return disciplineRepository.findById(id).orElseThrow(() -> new NotFoundException(NOT_OFFERED_MESSAGE));
    }

    private EnrollmentResponse toResponse(Enrollment enrollment, Curriculum curriculum, Discipline discipline) {
        EnrolledDisciplineResponse disciplineResponse = new EnrolledDisciplineResponse(discipline.getId(),
                discipline.getCode(), discipline.getName(), discipline.getCredits());
        return new EnrollmentResponse(enrollment.getId(), curriculum.getId(), curriculum.getSemester(),
                disciplineResponse, enrollment.getType(), enrollment.getStatus(), enrollment.getEnrolledAt(),
                enrollment.getCancelledAt());
    }
}
