package dev.joaomario.enrollment.service;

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
import dev.joaomario.enrollment.model.EnrollmentPeriod;
import dev.joaomario.enrollment.model.EnrollmentStatus;
import dev.joaomario.enrollment.model.EnrollmentType;
import dev.joaomario.enrollment.model.Professor;
import dev.joaomario.enrollment.model.Secretary;
import dev.joaomario.enrollment.model.Student;
import dev.joaomario.enrollment.model.User;
import dev.joaomario.enrollment.repository.CourseRepository;
import dev.joaomario.enrollment.repository.CurriculumRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
import dev.joaomario.enrollment.repository.EnrollmentRepository;
import dev.joaomario.enrollment.repository.StudentRepository;
import dev.joaomario.enrollment.security.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    private static final Instant NOW = Instant.parse("2027-02-03T13:30:00Z");
    private static final LocalDate PERIOD_START = LocalDate.of(2027, 2, 1);
    private static final LocalDate PERIOD_END = LocalDate.of(2027, 2, 15);
    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CurriculumRepository curriculumRepository;

    @Mock
    private DisciplineRepository disciplineRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private BillingNotifier billingNotifier;

    private final Student maria = withId(new Student("aluno.maria", "hash", "Maria", NOW, "2027001", "course-1"),
            "student-1");
    private final Discipline modular = withId(new Discipline("ES-201", "Programação Modular", 4, "course-1"), "d-1");

    private EnrollmentService serviceOn(Instant now) {
        return new EnrollmentService(enrollmentRepository, curriculumRepository, disciplineRepository,
                studentRepository, courseRepository, currentUserProvider, billingNotifier, Clock.fixed(now, ZONE));
    }

    private static <T> T withId(T document, String id) {
        ReflectionTestUtils.setField(document, "id", id);
        return document;
    }

    private Curriculum curriculumWithOffering() {
        Curriculum curriculum = withId(new Curriculum("2027/1", new EnrollmentPeriod(PERIOD_START, PERIOD_END), NOW),
                "c-1");
        curriculum.addOffering("d-1", "p-1");
        return curriculum;
    }

    private static EnrollmentRequest request(EnrollmentType type) {
        return new EnrollmentRequest("c-1", "d-1", type);
    }

    @BeforeEach
    void loggedInAsMaria() {
        lenient().when(currentUserProvider.getCurrentUser()).thenReturn(maria);
    }

    private void curriculumExists(Curriculum curriculum) {
        when(curriculumRepository.findById("c-1")).thenReturn(Optional.of(curriculum));
    }

    @Test
    void validEnrollmentIsSavedAsActive() {
        curriculumExists(curriculumWithOffering());
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(disciplineRepository.findById("d-1")).thenReturn(Optional.of(modular));

        EnrollmentResponse response = serviceOn(NOW).enroll(request(EnrollmentType.MANDATORY));

        assertThat(response.status()).isEqualTo(EnrollmentStatus.ACTIVE);
        assertThat(response.type()).isEqualTo(EnrollmentType.MANDATORY);
        assertThat(response.semester()).isEqualTo("2027/1");
        assertThat(response.discipline().code()).isEqualTo("ES-201");
        assertThat(response.enrolledAt()).isEqualTo(NOW);
        verify(enrollmentRepository).save(argThat(enrollment ->
                enrollment.getStudentId().equals("student-1")));
        verify(billingNotifier).notifyEnrollmentChanged(eq("student-1"), argThat(curriculum ->
                curriculum.getId().equals("c-1")));
    }

    @Test
    void rejectsEnrollmentBeforeThePeriodStarts() {
        curriculumExists(curriculumWithOffering());

        assertThatThrownBy(() -> serviceOn(Instant.parse("2027-01-31T15:00:00Z")).enroll(request(EnrollmentType.MANDATORY)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Período de matrículas fechado.");
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void rejectsEnrollmentAfterThePeriodEnds() {
        curriculumExists(curriculumWithOffering());

        assertThatThrownBy(() -> serviceOn(Instant.parse("2027-02-16T15:00:00Z")).enroll(request(EnrollmentType.MANDATORY)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Período de matrículas fechado.");
    }

    @Test
    void rejectsEnrollmentWhenThePeriodWasClosed() {
        Curriculum curriculum = curriculumWithOffering();
        ReflectionTestUtils.setField(curriculum.getEnrollmentPeriod(), "closedAt", NOW);
        curriculumExists(curriculum);

        assertThatThrownBy(() -> serviceOn(NOW).enroll(request(EnrollmentType.MANDATORY)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Período de matrículas fechado.");
    }

    @Test
    void rejectsTheFifthMandatoryEnrollment() {
        curriculumExists(curriculumWithOffering());
        when(enrollmentRepository.countByStudentIdAndCurriculumIdAndTypeAndStatus("student-1", "c-1",
                EnrollmentType.MANDATORY, EnrollmentStatus.ACTIVE)).thenReturn(4L);

        assertThatThrownBy(() -> serviceOn(NOW).enroll(request(EnrollmentType.MANDATORY)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Você já tem 4 matrículas obrigatórias ativas neste semestre.");
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void rejectsTheThirdOptionalEnrollment() {
        curriculumExists(curriculumWithOffering());
        when(enrollmentRepository.countByStudentIdAndCurriculumIdAndTypeAndStatus("student-1", "c-1",
                EnrollmentType.OPTIONAL, EnrollmentStatus.ACTIVE)).thenReturn(2L);

        assertThatThrownBy(() -> serviceOn(NOW).enroll(request(EnrollmentType.OPTIONAL)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Você já tem 2 matrículas optativas ativas neste semestre.");
    }

    @Test
    void rejectsTheSameDisciplineTwice() {
        curriculumExists(curriculumWithOffering());
        when(enrollmentRepository.existsByStudentIdAndCurriculumIdAndDisciplineIdAndStatus("student-1", "c-1", "d-1",
                EnrollmentStatus.ACTIVE)).thenReturn(true);

        assertThatThrownBy(() -> serviceOn(NOW).enroll(request(EnrollmentType.OPTIONAL)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Você já está matriculado nesta disciplina.");
    }

    @Test
    void rejectsTheSixtyFirstStudent() {
        curriculumExists(curriculumWithOffering());
        when(enrollmentRepository.countByCurriculumIdAndDisciplineIdAndStatus("c-1", "d-1", EnrollmentStatus.ACTIVE))
                .thenReturn(60L);

        assertThatThrownBy(() -> serviceOn(NOW).enroll(request(EnrollmentType.MANDATORY)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Inscrições encerradas: a disciplina atingiu 60 alunos.");
        verify(enrollmentRepository, never()).save(any());
        verifyNoInteractions(billingNotifier);
    }

    @Test
    void rejectsDisciplineThatIsNotOffered() {
        curriculumExists(curriculumWithOffering());

        assertThatThrownBy(() -> serviceOn(NOW).enroll(new EnrollmentRequest("c-1", "d-9", EnrollmentType.MANDATORY)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void cancellingAnotherStudentsEnrollmentIsForbidden() {
        Enrollment pedros = new Enrollment("student-2", "c-1", "d-1", EnrollmentType.MANDATORY, NOW);
        when(enrollmentRepository.findById("e-1")).thenReturn(Optional.of(pedros));

        assertThatThrownBy(() -> serviceOn(NOW).cancel("e-1"))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Você só pode cancelar as suas matrículas.");
        assertThat(pedros.isActive()).isTrue();
        verify(enrollmentRepository, never()).save(any());
        verifyNoInteractions(billingNotifier);
    }

    @Test
    void cancellingOutsideThePeriodIsRejected() {
        Enrollment marias = new Enrollment("student-1", "c-1", "d-1", EnrollmentType.MANDATORY, NOW);
        when(enrollmentRepository.findById("e-1")).thenReturn(Optional.of(marias));
        curriculumExists(curriculumWithOffering());

        assertThatThrownBy(() -> serviceOn(Instant.parse("2027-02-16T15:00:00Z")).cancel("e-1"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Período de matrículas fechado.");
        assertThat(marias.isActive()).isTrue();
    }

    @Test
    void cancellingFreesTheVacancyForANewEnrollment() {
        Enrollment marias = new Enrollment("student-1", "c-1", "d-1", EnrollmentType.MANDATORY, NOW);
        when(enrollmentRepository.findById("e-1")).thenReturn(Optional.of(marias));
        curriculumExists(curriculumWithOffering());
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(disciplineRepository.findById("d-1")).thenReturn(Optional.of(modular));
        when(enrollmentRepository.countByCurriculumIdAndDisciplineIdAndStatus("c-1", "d-1", EnrollmentStatus.ACTIVE))
                .thenReturn(59L);

        EnrollmentResponse cancelled = serviceOn(NOW).cancel("e-1");
        EnrollmentResponse enrolledAgain = serviceOn(NOW).enroll(request(EnrollmentType.MANDATORY));

        assertThat(cancelled.status()).isEqualTo(EnrollmentStatus.CANCELLED);
        assertThat(cancelled.cancelledAt()).isEqualTo(NOW);
        assertThat(enrolledAgain.status()).isEqualTo(EnrollmentStatus.ACTIVE);
        verify(billingNotifier, times(2)).notifyEnrollmentChanged(eq("student-1"), any(Curriculum.class));
    }

    private void rosterOf(String curriculumId) {
        Curriculum curriculum = curriculumWithOffering();
        when(curriculumRepository.findById(curriculumId)).thenReturn(Optional.of(curriculum));
    }

    private void loggedInAs(User user) {
        when(currentUserProvider.getCurrentUser()).thenReturn(user);
    }

    @Test
    void professorOfTheOfferingSeesTheRosterSortedByName() {
        loggedInAs(withId(new Professor("prof.ana", "hash", "Ana", NOW), "p-1"));
        rosterOf("c-1");
        Student pedro = withId(new Student("aluno.pedro", "hash", "Pedro Antunes", NOW, "2027002", "course-1"), "student-2");
        when(enrollmentRepository.findByCurriculumIdAndDisciplineIdAndStatusIn("c-1", "d-1",
                List.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.CONFIRMED, EnrollmentStatus.DISCIPLINE_CANCELLED))).thenReturn(List.of(
                new Enrollment("student-2", "c-1", "d-1", EnrollmentType.OPTIONAL, NOW),
                new Enrollment("student-1", "c-1", "d-1", EnrollmentType.MANDATORY, NOW)));
        when(studentRepository.findAllById(List.of("student-2", "student-1"))).thenReturn(List.of(pedro, maria));
        when(courseRepository.findAll()).thenReturn(List.of(withId(new Course("Engenharia de Software", 240), "course-1")));

        List<RosterEntryResponse> roster = serviceOn(NOW).listRoster("c-1", "d-1");

        assertThat(roster).extracting(RosterEntryResponse::name).containsExactly("Maria", "Pedro Antunes");
        assertThat(roster.getFirst().registrationNumber()).isEqualTo("2027001");
        assertThat(roster.getFirst().courseName()).isEqualTo("Engenharia de Software");
        assertThat(roster.getLast().type()).isEqualTo(EnrollmentType.OPTIONAL);
    }

    @Test
    void professorOfAnotherOfferingIsForbidden() {
        loggedInAs(withId(new Professor("prof.bruno", "hash", "Bruno", NOW), "p-2"));
        rosterOf("c-1");

        assertThatThrownBy(() -> serviceOn(NOW).listRoster("c-1", "d-1"))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Você não tem acesso a esta turma.");
        verify(enrollmentRepository, never()).findByCurriculumIdAndDisciplineIdAndStatusIn(any(), any(), any());
    }

    @Test
    void secretarySeesAnyRoster() {
        loggedInAs(withId(new Secretary("secretaria", "hash", "Secretaria Acadêmica", NOW), "s-1"));
        rosterOf("c-1");
        when(enrollmentRepository.findByCurriculumIdAndDisciplineIdAndStatusIn("c-1", "d-1",
                List.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.CONFIRMED, EnrollmentStatus.DISCIPLINE_CANCELLED))).thenReturn(List.of());

        assertThat(serviceOn(NOW).listRoster("c-1", "d-1")).isEmpty();
    }

    @Test
    void studentCannotSeeARoster() {
        rosterOf("c-1");

        assertThatThrownBy(() -> serviceOn(NOW).listRoster("c-1", "d-1")).isInstanceOf(ForbiddenException.class);
    }

    @Test
    void rosterAsksForActiveConfirmedAndDisciplineCancelledEnrollments() {
        loggedInAs(withId(new Secretary("secretaria", "hash", "Secretaria Acadêmica", NOW), "s-1"));
        rosterOf("c-1");

        serviceOn(NOW).listRoster("c-1", "d-1");

        verify(enrollmentRepository).findByCurriculumIdAndDisciplineIdAndStatusIn("c-1", "d-1",
                List.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.CONFIRMED, EnrollmentStatus.DISCIPLINE_CANCELLED));
    }
}
