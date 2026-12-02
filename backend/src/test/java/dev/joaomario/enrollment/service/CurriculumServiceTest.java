package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.curriculum.CloseResultResponse;
import dev.joaomario.enrollment.dto.curriculum.CurriculumCreateRequest;
import dev.joaomario.enrollment.dto.curriculum.CurriculumResponse;
import dev.joaomario.enrollment.dto.curriculum.OfferingRequest;
import dev.joaomario.enrollment.dto.curriculum.PeriodRequest;
import dev.joaomario.enrollment.dto.professor.ProfessorOfferingResponse;
import dev.joaomario.enrollment.exception.BusinessRuleException;
import dev.joaomario.enrollment.exception.NotFoundException;
import dev.joaomario.enrollment.model.Curriculum;
import dev.joaomario.enrollment.model.Discipline;
import dev.joaomario.enrollment.model.Enrollment;
import dev.joaomario.enrollment.model.EnrollmentPeriod;
import dev.joaomario.enrollment.model.EnrollmentStatus;
import dev.joaomario.enrollment.model.EnrollmentType;
import dev.joaomario.enrollment.model.OfferingStatus;
import dev.joaomario.enrollment.model.PeriodStatus;
import dev.joaomario.enrollment.model.Professor;
import dev.joaomario.enrollment.repository.CurriculumRepository;
import dev.joaomario.enrollment.repository.DisciplineRepository;
import dev.joaomario.enrollment.repository.EnrollmentRepository;
import dev.joaomario.enrollment.repository.ProfessorRepository;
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
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurriculumServiceTest {

    private static final Instant NOW = Instant.parse("2027-02-03T13:30:00Z");
    private static final LocalDate TODAY = LocalDate.of(2027, 2, 3);

    @Mock
    private CurriculumRepository curriculumRepository;

    @Mock
    private DisciplineRepository disciplineRepository;

    @Mock
    private ProfessorRepository professorRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private BillingNotifier billingNotifier;

    @Mock
    private CurrentUserProvider currentUserProvider;

    private CurriculumService curriculumService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW, ZoneId.of("America/Sao_Paulo"));
        curriculumService = new CurriculumService(curriculumRepository, disciplineRepository, professorRepository,
                enrollmentRepository, billingNotifier, currentUserProvider, fixedClock);
    }

    private static Curriculum curriculum(String id, String semester, LocalDate start, LocalDate end) {
        Curriculum curriculum = new Curriculum(semester, new EnrollmentPeriod(start, end), NOW);
        ReflectionTestUtils.setField(curriculum, "id", id);
        return curriculum;
    }

    private static <T> T withId(T document, String id) {
        ReflectionTestUtils.setField(document, "id", id);
        return document;
    }

    @Test
    void createsCurriculumWithItsPeriod() {
        when(curriculumRepository.existsBySemester("2027/1")).thenReturn(false);
        when(curriculumRepository.save(any(Curriculum.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CurriculumResponse response = curriculumService.create(
                new CurriculumCreateRequest("2027/1", TODAY, TODAY.plusDays(14)));

        assertThat(response.semester()).isEqualTo("2027/1");
        assertThat(response.period().status()).isEqualTo(PeriodStatus.OPEN);
        assertThat(response.offerings()).isEmpty();
    }

    @Test
    void rejectsDuplicateSemesterWithFieldError() {
        when(curriculumRepository.existsBySemester("2027/1")).thenReturn(true);

        assertThatThrownBy(() -> curriculumService.create(new CurriculumCreateRequest("2027/1", TODAY, TODAY)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Já existe um currículo para este semestre.")
                .extracting("field").isEqualTo("semester");
        verify(curriculumRepository, never()).save(any());
    }

    @Test
    void rejectsPeriodWithStartAfterEnd() {
        when(curriculumRepository.existsBySemester("2027/1")).thenReturn(false);

        assertThatThrownBy(() -> curriculumService.create(
                new CurriculumCreateRequest("2027/1", TODAY.plusDays(1), TODAY)))
                .isInstanceOf(BusinessRuleException.class);
        verify(curriculumRepository, never()).save(any());
    }

    @Test
    void currentPrefersTheCurriculumWithOpenPeriodToday() {
        Curriculum newer = curriculum("c-2", "2027/2", TODAY.plusMonths(5), TODAY.plusMonths(6));
        Curriculum open = curriculum("c-1", "2027/1", TODAY.minusDays(2), TODAY.plusDays(10));
        when(curriculumRepository.findAllByOrderBySemesterDesc()).thenReturn(List.of(newer, open));

        assertThat(curriculumService.getCurrent().id()).isEqualTo("c-1");
    }

    @Test
    void currentFallsBackToTheNewestSemester() {
        Curriculum newer = curriculum("c-2", "2027/2", TODAY.plusMonths(5), TODAY.plusMonths(6));
        Curriculum older = curriculum("c-1", "2026/2", TODAY.minusMonths(6), TODAY.minusMonths(5));
        when(curriculumRepository.findAllByOrderBySemesterDesc()).thenReturn(List.of(newer, older));

        assertThat(curriculumService.getCurrent().id()).isEqualTo("c-2");
    }

    @Test
    void currentThrowsNotFoundWhenThereIsNoCurriculum() {
        when(curriculumRepository.findAllByOrderBySemesterDesc()).thenReturn(List.of());

        assertThatThrownBy(() -> curriculumService.getCurrent())
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Nenhum currículo cadastrado.");
    }

    @Test
    void addOfferingReturnsOfferingWithDisciplineAndProfessorNames() {
        Curriculum curriculum = curriculum("c-1", "2027/1", TODAY, TODAY.plusDays(14));
        Discipline discipline = withId(new Discipline("ES-201", "Programação Modular", 4, "course-1"), "d-1");
        Professor professor = withId(new Professor("prof.ana", "hash", "Ana Ribeiro", NOW), "p-1");
        when(curriculumRepository.findById("c-1")).thenReturn(Optional.of(curriculum));
        when(disciplineRepository.findById("d-1")).thenReturn(Optional.of(discipline));
        when(professorRepository.findById("p-1")).thenReturn(Optional.of(professor));
        when(curriculumRepository.save(curriculum)).thenReturn(curriculum);
        when(disciplineRepository.findAllById(anyList())).thenReturn(List.of(discipline));
        when(professorRepository.findAllById(anyList())).thenReturn(List.of(professor));

        CurriculumResponse response = curriculumService.addOffering("c-1", new OfferingRequest("d-1", "p-1"));

        assertThat(response.offerings()).singleElement().satisfies(offering -> {
            assertThat(offering.code()).isEqualTo("ES-201");
            assertThat(offering.professorName()).isEqualTo("Ana Ribeiro");
            assertThat(offering.status()).isEqualTo(OfferingStatus.OPEN);
            assertThat(offering.enrolledStudents()).isZero();
            assertThat(offering.vacancies()).isEqualTo(60);
        });
    }

    @Test
    void addOfferingRejectsTheSameDisciplineTwice() {
        Curriculum curriculum = curriculum("c-1", "2027/1", TODAY, TODAY.plusDays(14));
        curriculum.addOffering("d-1", "p-1");
        when(curriculumRepository.findById("c-1")).thenReturn(Optional.of(curriculum));
        when(disciplineRepository.findById("d-1"))
                .thenReturn(Optional.of(withId(new Discipline("ES-201", "Programação Modular", 4, "course-1"), "d-1")));
        when(professorRepository.findById("p-2"))
                .thenReturn(Optional.of(withId(new Professor("prof.bruno", "hash", "Bruno", NOW), "p-2")));

        assertThatThrownBy(() -> curriculumService.addOffering("c-1", new OfferingRequest("d-1", "p-2")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Esta disciplina já está ofertada neste semestre.");
        verify(curriculumRepository, never()).save(any());
    }

    @Test
    void addOfferingRejectsUnknownDiscipline() {
        when(curriculumRepository.findById("c-1"))
                .thenReturn(Optional.of(curriculum("c-1", "2027/1", TODAY, TODAY.plusDays(14))));
        when(disciplineRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> curriculumService.addOffering("c-1", new OfferingRequest("missing", "p-1")))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Disciplina não encontrada.");
    }

    @Test
    void offeringResponseCountsEnrolledStudentsAndVacancies() {
        Curriculum curriculum = curriculum("c-1", "2027/1", TODAY, TODAY.plusDays(14));
        curriculum.addOffering("d-1", "p-1");
        when(curriculumRepository.findById("c-1")).thenReturn(Optional.of(curriculum));
        when(disciplineRepository.findAllById(anyList()))
                .thenReturn(List.of(withId(new Discipline("ES-201", "Programação Modular", 4, "course-1"), "d-1")));
        when(professorRepository.findAllById(anyList()))
                .thenReturn(List.of(withId(new Professor("prof.ana", "hash", "Ana", NOW), "p-1")));
        when(enrollmentRepository.countByCurriculumIdAndDisciplineIdAndStatusIn("c-1", "d-1",
                List.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.CONFIRMED, EnrollmentStatus.DISCIPLINE_CANCELLED))).thenReturn(58L);

        CurriculumResponse response = curriculumService.get("c-1");

        assertThat(response.offerings().getFirst().enrolledStudents()).isEqualTo(58);
        assertThat(response.offerings().getFirst().vacancies()).isEqualTo(2);
    }

    @Test
    void removingAnOfferingWithActiveEnrollmentsIsRejected() {
        Curriculum curriculum = curriculum("c-1", "2027/1", TODAY, TODAY.plusDays(14));
        curriculum.addOffering("d-1", "p-1");
        when(curriculumRepository.findById("c-1")).thenReturn(Optional.of(curriculum));
        when(enrollmentRepository.existsByCurriculumIdAndDisciplineIdAndStatus("c-1", "d-1", EnrollmentStatus.ACTIVE))
                .thenReturn(true);

        assertThatThrownBy(() -> curriculumService.removeOffering("c-1", "d-1"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Não é possível remover uma oferta com matrículas ativas.");
        assertThat(curriculum.findOffering("d-1")).isPresent();
        verify(curriculumRepository, never()).save(any());
    }

    @Test
    void changingAClosedCurriculumIsRejected() {
        Curriculum curriculum = curriculum("c-1", "2027/1", TODAY.minusDays(10), TODAY.minusDays(1));
        ReflectionTestUtils.setField(curriculum.getEnrollmentPeriod(), "closedAt", NOW);
        when(curriculumRepository.findById("c-1")).thenReturn(Optional.of(curriculum));

        assertThatThrownBy(() -> curriculumService.reschedule("c-1", new PeriodRequest(TODAY, TODAY.plusDays(5))))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> curriculumService.removeOffering("c-1", "d-1"))
                .isInstanceOf(BusinessRuleException.class);
        verify(curriculumRepository, never()).save(any());
    }

    @Test
    void closeActivatesOfferingWithThreeStudentsAndCancelsOfferingWithTwo() {
        Curriculum curriculum = curriculum("c-1", "2027/1", TODAY.minusDays(5), TODAY.plusDays(5));
        curriculum.addOffering("d-1", "p-1");
        curriculum.addOffering("d-2", "p-1");
        List<Enrollment> enrollments = List.of(
                new Enrollment("s-1", "c-1", "d-1", EnrollmentType.MANDATORY, NOW),
                new Enrollment("s-2", "c-1", "d-1", EnrollmentType.MANDATORY, NOW),
                new Enrollment("s-3", "c-1", "d-1", EnrollmentType.OPTIONAL, NOW),
                new Enrollment("s-1", "c-1", "d-2", EnrollmentType.MANDATORY, NOW),
                new Enrollment("s-4", "c-1", "d-2", EnrollmentType.MANDATORY, NOW));
        when(curriculumRepository.findById("c-1")).thenReturn(Optional.of(curriculum));
        when(enrollmentRepository.findByCurriculumIdAndStatus("c-1", EnrollmentStatus.ACTIVE)).thenReturn(enrollments);

        CloseResultResponse result = curriculumService.close("c-1");

        assertThat(result.activeOfferings()).isEqualTo(1);
        assertThat(result.cancelledOfferings()).isEqualTo(1);
        assertThat(result.notifiedStudents()).isEqualTo(4);
        assertThat(curriculum.findOffering("d-1").orElseThrow().getStatus()).isEqualTo(OfferingStatus.ACTIVE);
        assertThat(curriculum.findOffering("d-2").orElseThrow().getStatus()).isEqualTo(OfferingStatus.CANCELLED);
        assertThat(enrollments.subList(0, 3)).allMatch(enrollment -> enrollment.getStatus() == EnrollmentStatus.CONFIRMED);
        assertThat(enrollments.subList(3, 5))
                .allMatch(enrollment -> enrollment.getStatus() == EnrollmentStatus.DISCIPLINE_CANCELLED);
        verify(curriculumRepository).save(curriculum);
        verify(enrollmentRepository).saveAll(enrollments);
        for (String studentId : List.of("s-1", "s-2", "s-3", "s-4")) {
            verify(billingNotifier).notifyEnrollmentClosed(studentId, curriculum);
        }
    }

    @Test
    void closeBeforeTheStartDateIsRejectedWithoutSavingAnything() {
        Curriculum curriculum = curriculum("c-1", "2027/1", TODAY.plusDays(1), TODAY.plusDays(10));
        when(curriculumRepository.findById("c-1")).thenReturn(Optional.of(curriculum));
        when(enrollmentRepository.findByCurriculumIdAndStatus("c-1", EnrollmentStatus.ACTIVE)).thenReturn(List.of());

        assertThatThrownBy(() -> curriculumService.close("c-1"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("O período de matrículas só pode ser encerrado a partir da data de início.");
        verify(curriculumRepository, never()).save(any());
        verifyNoInteractions(billingNotifier);
    }

    @Test
    void closingTwiceIsRejected() {
        Curriculum curriculum = curriculum("c-1", "2027/1", TODAY.minusDays(5), TODAY.plusDays(5));
        ReflectionTestUtils.setField(curriculum.getEnrollmentPeriod(), "closedAt", NOW);
        when(curriculumRepository.findById("c-1")).thenReturn(Optional.of(curriculum));
        when(enrollmentRepository.findByCurriculumIdAndStatus("c-1", EnrollmentStatus.ACTIVE)).thenReturn(List.of());

        assertThatThrownBy(() -> curriculumService.close("c-1"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("O período de matrículas deste semestre já foi encerrado.");
        verify(curriculumRepository, never()).save(any());
    }

    @Test
    void professorSeesOnlyTheirOwnOfferingsWithTheNumberOfStudents() {
        Professor ana = withId(new Professor("prof.ana", "hash", "Ana", NOW), "p-1");
        Curriculum older = curriculum("c-1", "2026/2", TODAY.minusMonths(6), TODAY.minusMonths(5));
        older.addOffering("d-1", "p-1");
        older.addOffering("d-2", "p-2");
        Curriculum newer = curriculum("c-2", "2027/1", TODAY, TODAY.plusDays(14));
        newer.addOffering("d-3", "p-1");
        when(currentUserProvider.getCurrentUser()).thenReturn(ana);
        when(curriculumRepository.findByOfferingsProfessorIdOrderBySemesterDesc("p-1")).thenReturn(List.of(newer, older));
        when(disciplineRepository.findAllById(List.of("d-3")))
                .thenReturn(List.of(withId(new Discipline("ES-301", "Arquitetura de Software", 4, "course-1"), "d-3")));
        when(disciplineRepository.findAllById(List.of("d-1")))
                .thenReturn(List.of(withId(new Discipline("ES-101", "Algoritmos", 4, "course-1"), "d-1")));
        when(enrollmentRepository.countByCurriculumIdAndDisciplineIdAndStatusIn("c-2", "d-3",
                List.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.CONFIRMED, EnrollmentStatus.DISCIPLINE_CANCELLED))).thenReturn(3L);

        List<ProfessorOfferingResponse> offerings = curriculumService.listProfessorOfferings();

        assertThat(offerings).extracting(ProfessorOfferingResponse::semester, ProfessorOfferingResponse::code)
                .containsExactly(tuple("2027/1", "ES-301"),
                        tuple("2026/2", "ES-101"));
        assertThat(offerings.getFirst().enrolledStudents()).isEqualTo(3);
    }

    @Test
    void cancelledOfferingKeepsItsStudentCountAfterClosing() {
        Curriculum curriculum = curriculum("c-1", "2027/1", TODAY.minusDays(5), TODAY.plusDays(5));
        curriculum.addOffering("d-1", "p-1");
        curriculum.closeEnrollment(Map.of("d-1", 2L), TODAY, NOW);
        when(curriculumRepository.findById("c-1")).thenReturn(Optional.of(curriculum));
        when(disciplineRepository.findAllById(anyList()))
                .thenReturn(List.of(withId(new Discipline("ES-202", "Banco de Dados", 4, "course-1"), "d-1")));
        when(professorRepository.findAllById(anyList()))
                .thenReturn(List.of(withId(new Professor("prof.ana", "hash", "Ana", NOW), "p-1")));
        when(enrollmentRepository.countByCurriculumIdAndDisciplineIdAndStatusIn("c-1", "d-1",
                List.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.CONFIRMED, EnrollmentStatus.DISCIPLINE_CANCELLED)))
                .thenReturn(2L);

        CurriculumResponse response = curriculumService.get("c-1");

        assertThat(response.offerings().getFirst().status()).isEqualTo(OfferingStatus.CANCELLED);
        assertThat(response.offerings().getFirst().enrolledStudents()).isEqualTo(2);
    }
}
