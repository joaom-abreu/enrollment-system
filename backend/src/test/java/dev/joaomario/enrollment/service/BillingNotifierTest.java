package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.billing.BillingNotificationResponse;
import dev.joaomario.enrollment.model.BillingNotification;
import dev.joaomario.enrollment.model.BillingReason;
import dev.joaomario.enrollment.model.Curriculum;
import dev.joaomario.enrollment.model.Discipline;
import dev.joaomario.enrollment.model.Enrollment;
import dev.joaomario.enrollment.model.EnrollmentPeriod;
import dev.joaomario.enrollment.model.EnrollmentStatus;
import dev.joaomario.enrollment.model.EnrollmentType;
import dev.joaomario.enrollment.model.Student;
import dev.joaomario.enrollment.repository.BillingNotificationRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
import dev.joaomario.enrollment.repository.EnrollmentRepository;
import dev.joaomario.enrollment.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillingNotifierTest {

    private static final Instant NOW = Instant.parse("2027-02-03T13:30:00Z");

    @Mock
    private BillingNotificationRepository billingNotificationRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private DisciplineRepository disciplineRepository;

    @Mock
    private StudentRepository studentRepository;

    private BillingNotifier billingNotifier;
    private Curriculum curriculum;

    private static <T> T withId(T document, String id) {
        ReflectionTestUtils.setField(document, "id", id);
        return document;
    }

    @BeforeEach
    void setUp() {
        billingNotifier = new BillingNotifier(billingNotificationRepository, enrollmentRepository, disciplineRepository,
                studentRepository, Clock.fixed(NOW, ZoneId.of("America/Sao_Paulo")));
        curriculum = withId(new Curriculum("2027/1",
                new EnrollmentPeriod(LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 15)), NOW), "c-1");
    }

    private Enrollment active(String disciplineId) {
        return new Enrollment("student-1", "c-1", disciplineId, EnrollmentType.MANDATORY, NOW);
    }

    private BillingNotification savedNotification() {
        ArgumentCaptor<BillingNotification> saved = ArgumentCaptor.forClass(BillingNotification.class);
        verify(billingNotificationRepository).save(saved.capture());
        return saved.getValue();
    }

    @Test
    void sendsTheCurrentActiveDisciplinesAndTheirCreditsAfterAnEnrollment() {
        when(enrollmentRepository.findByStudentIdAndCurriculumIdAndStatus("student-1", "c-1", EnrollmentStatus.ACTIVE))
                .thenReturn(List.of(active("d-2"), active("d-1")));
        when(disciplineRepository.findAllById(List.of("d-2", "d-1"))).thenReturn(List.of(
                withId(new Discipline("ES-204", "Engenharia de Requisitos", 2, "course-1"), "d-2"),
                withId(new Discipline("ES-201", "Programação Modular", 4, "course-1"), "d-1")));

        billingNotifier.notifyEnrollmentChanged("student-1", curriculum);

        BillingNotification notification = savedNotification();
        assertThat(notification.getDisciplineCodes()).containsExactly("ES-201", "ES-204");
        assertThat(notification.getTotalCredits()).isEqualTo(6);
        assertThat(notification.getSemester()).isEqualTo("2027/1");
        assertThat(notification.getReason()).isEqualTo(BillingReason.ENROLLMENT_CHANGED);
        assertThat(notification.getSentAt()).isEqualTo(NOW);
    }

    @Test
    void afterACancellationTheListHasOnlyTheDisciplinesStillActive() {
        when(enrollmentRepository.findByStudentIdAndCurriculumIdAndStatus("student-1", "c-1", EnrollmentStatus.ACTIVE))
                .thenReturn(List.of(active("d-1")));
        when(disciplineRepository.findAllById(List.of("d-1"))).thenReturn(List.of(
                withId(new Discipline("ES-201", "Programação Modular", 4, "course-1"), "d-1")));

        billingNotifier.notifyEnrollmentChanged("student-1", curriculum);

        BillingNotification notification = savedNotification();
        assertThat(notification.getDisciplineCodes()).containsExactly("ES-201");
        assertThat(notification.getTotalCredits()).isEqualTo(4);
    }

    @Test
    void cancellingTheLastEnrollmentSendsAnEmptyList() {
        when(enrollmentRepository.findByStudentIdAndCurriculumIdAndStatus("student-1", "c-1", EnrollmentStatus.ACTIVE))
                .thenReturn(List.of());
        when(disciplineRepository.findAllById(anyList())).thenReturn(List.of());

        billingNotifier.notifyEnrollmentChanged("student-1", curriculum);

        BillingNotification notification = savedNotification();
        assertThat(notification.getDisciplineCodes()).isEmpty();
        assertThat(notification.getTotalCredits()).isZero();
    }

    @Test
    void listSentShowsStudentNameAndRegistrationNumber() {
        BillingNotification notification = new BillingNotification("student-1", "c-1", "2027/1", List.of("ES-201"), 4,
                BillingReason.ENROLLMENT_CHANGED, NOW);
        when(billingNotificationRepository.findAllByOrderBySentAtDesc()).thenReturn(List.of(notification));
        when(studentRepository.findAllById(List.of("student-1"))).thenReturn(List.of(
                withId(new Student("aluno.maria", "hash", "Maria Fernandes", NOW, "2027001", "course-1"), "student-1")));

        List<BillingNotificationResponse> responses = billingNotifier.listSent();

        assertThat(responses).singleElement().satisfies(response -> {
            assertThat(response.studentName()).isEqualTo("Maria Fernandes");
            assertThat(response.registrationNumber()).isEqualTo("2027001");
            assertThat(response.disciplineCodes()).containsExactly("ES-201");
        });
    }

    @Test
    void finalNotificationHasOnlyTheConfirmedDisciplines() {
        when(enrollmentRepository.findByStudentIdAndCurriculumIdAndStatus("student-1", "c-1", EnrollmentStatus.CONFIRMED))
                .thenReturn(List.of(active("d-1")));
        when(disciplineRepository.findAllById(List.of("d-1"))).thenReturn(List.of(
                withId(new Discipline("ES-201", "Programação Modular", 4, "course-1"), "d-1")));

        billingNotifier.notifyEnrollmentClosed("student-1", curriculum);

        BillingNotification notification = savedNotification();
        assertThat(notification.getDisciplineCodes()).containsExactly("ES-201");
        assertThat(notification.getTotalCredits()).isEqualTo(4);
        assertThat(notification.getReason()).isEqualTo(BillingReason.ENROLLMENT_CLOSED);
    }
}
