package dev.joaomario.enrollment.model;

import dev.joaomario.enrollment.exception.BusinessRuleException;
import dev.joaomario.enrollment.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CurriculumTest {

    private static final LocalDate START = LocalDate.of(2027, 2, 1);
    private static final LocalDate END = LocalDate.of(2027, 2, 15);

    private Curriculum newCurriculum() {
        return new Curriculum("2027/1", new EnrollmentPeriod(START, END), Instant.parse("2027-01-10T12:00:00Z"));
    }

    private void close(Curriculum curriculum) {
        ReflectionTestUtils.setField(curriculum.getEnrollmentPeriod(), "closedAt", Instant.parse("2027-02-16T12:00:00Z"));
    }

    @Test
    void addOfferingCreatesAnOpenOffering() {
        Curriculum curriculum = newCurriculum();

        curriculum.addOffering("discipline-1", "professor-1");

        Offering offering = curriculum.findOffering("discipline-1").orElseThrow();
        assertThat(offering.getProfessorId()).isEqualTo("professor-1");
        assertThat(offering.getStatus()).isEqualTo(OfferingStatus.OPEN);
    }

    @Test
    void rejectsTheSameDisciplineTwice() {
        Curriculum curriculum = newCurriculum();
        curriculum.addOffering("discipline-1", "professor-1");

        assertThatThrownBy(() -> curriculum.addOffering("discipline-1", "professor-2"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Esta disciplina já está ofertada neste semestre.");
        assertThat(curriculum.getOfferings()).hasSize(1);
    }

    @Test
    void removeOfferingTakesItOut() {
        Curriculum curriculum = newCurriculum();
        curriculum.addOffering("discipline-1", "professor-1");

        curriculum.removeOffering("discipline-1");

        assertThat(curriculum.findOffering("discipline-1")).isEmpty();
    }

    @Test
    void removingAnOfferingThatIsNotThereThrowsNotFound() {
        assertThatThrownBy(() -> newCurriculum().removeOffering("discipline-9"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void closedCurriculumRejectsAddingAndRemovingOfferings() {
        Curriculum curriculum = newCurriculum();
        curriculum.addOffering("discipline-1", "professor-1");
        close(curriculum);

        assertThatThrownBy(() -> curriculum.addOffering("discipline-2", "professor-1"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("O currículo deste semestre já foi encerrado.");
        assertThatThrownBy(() -> curriculum.removeOffering("discipline-1"))
                .isInstanceOf(BusinessRuleException.class);
        assertThat(curriculum.isClosed()).isTrue();
    }

    @Test
    void enrollmentIsOpenOnlyInsideThePeriod() {
        Curriculum curriculum = newCurriculum();

        assertThat(curriculum.isEnrollmentOpen(START)).isTrue();
        assertThat(curriculum.isEnrollmentOpen(END.plusDays(1))).isFalse();
    }

    @Test
    void offeringsListCannotBeChangedFromOutside() {
        Curriculum curriculum = newCurriculum();

        assertThatThrownBy(() -> curriculum.getOfferings().add(new Offering("x", "y")))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void closeEnrollmentClosesThePeriodAndConfirmsOrCancelsEachOffering() {
        Curriculum curriculum = newCurriculum();
        curriculum.addOffering("with-three", "professor-1");
        curriculum.addOffering("with-two", "professor-1");
        curriculum.addOffering("with-none", "professor-1");

        curriculum.closeEnrollment(Map.of("with-three", 3L, "with-two", 2L), START.plusDays(10),
                Instant.parse("2027-02-11T12:00:00Z"));

        assertThat(curriculum.isClosed()).isTrue();
        assertThat(curriculum.findOffering("with-three").orElseThrow().getStatus()).isEqualTo(OfferingStatus.ACTIVE);
        assertThat(curriculum.findOffering("with-two").orElseThrow().getStatus()).isEqualTo(OfferingStatus.CANCELLED);
        assertThat(curriculum.findOffering("with-none").orElseThrow().getStatus()).isEqualTo(OfferingStatus.CANCELLED);
    }
}
