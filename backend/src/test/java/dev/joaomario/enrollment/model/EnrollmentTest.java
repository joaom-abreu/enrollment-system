package dev.joaomario.enrollment.model;

import dev.joaomario.enrollment.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnrollmentTest {

    private static final Instant ENROLLED_AT = Instant.parse("2027-02-03T13:30:00Z");
    private static final Instant CANCELLED_AT = Instant.parse("2027-02-04T10:00:00Z");

    private Enrollment newEnrollment() {
        return new Enrollment("student-1", "curriculum-1", "discipline-1", EnrollmentType.MANDATORY, ENROLLED_AT);
    }

    @Test
    void startsActive() {
        assertThat(newEnrollment().isActive()).isTrue();
    }

    @Test
    void belongsOnlyToItsStudent() {
        Enrollment enrollment = newEnrollment();

        assertThat(enrollment.belongsTo("student-1")).isTrue();
        assertThat(enrollment.belongsTo("student-2")).isFalse();
    }

    @Test
    void cancelMarksCancelledWithTheDate() {
        Enrollment enrollment = newEnrollment();

        enrollment.cancel(CANCELLED_AT);

        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.CANCELLED);
        assertThat(enrollment.getCancelledAt()).isEqualTo(CANCELLED_AT);
        assertThat(enrollment.isActive()).isFalse();
    }

    @Test
    void cancellingTwiceIsRejected() {
        Enrollment enrollment = newEnrollment();
        enrollment.cancel(CANCELLED_AT);

        assertThatThrownBy(() -> enrollment.cancel(CANCELLED_AT))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Esta matrícula não está ativa.");
    }

    @Test
    void confirmTurnsActiveIntoConfirmed() {
        Enrollment enrollment = newEnrollment();

        enrollment.confirm();

        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.CONFIRMED);
    }

    @Test
    void markDisciplineCancelledTurnsActiveIntoDisciplineCancelled() {
        Enrollment enrollment = newEnrollment();

        enrollment.markDisciplineCancelled();

        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.DISCIPLINE_CANCELLED);
    }

    @Test
    void cancelledEnrollmentCannotBeConfirmed() {
        Enrollment enrollment = newEnrollment();
        enrollment.cancel(CANCELLED_AT);

        assertThatThrownBy(enrollment::confirm).isInstanceOf(BusinessRuleException.class);
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.CANCELLED);
    }
}
