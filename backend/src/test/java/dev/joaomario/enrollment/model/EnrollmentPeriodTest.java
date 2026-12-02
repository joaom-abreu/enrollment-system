package dev.joaomario.enrollment.model;

import dev.joaomario.enrollment.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnrollmentPeriodTest {

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate START = LocalDate.of(2027, 2, 1);
    private static final LocalDate END = LocalDate.of(2027, 2, 15);

    private static LocalDate todayAt(String instant) {
        return LocalDate.now(Clock.fixed(Instant.parse(instant), ZONE));
    }

    @Test
    void isScheduledBeforeTheStartDate() {
        EnrollmentPeriod period = new EnrollmentPeriod(START, END);

        assertThat(period.statusOn(todayAt("2027-01-31T15:00:00Z"))).isEqualTo(PeriodStatus.SCHEDULED);
    }

    @Test
    void isOpenFromStartToEndInclusive() {
        EnrollmentPeriod period = new EnrollmentPeriod(START, END);

        assertThat(period.statusOn(todayAt("2027-02-01T15:00:00Z"))).isEqualTo(PeriodStatus.OPEN);
        assertThat(period.statusOn(todayAt("2027-02-15T15:00:00Z"))).isEqualTo(PeriodStatus.OPEN);
        assertThat(period.isOpen(todayAt("2027-02-08T15:00:00Z"))).isTrue();
    }

    @Test
    void usesTheSaoPauloDateNotTheUtcDate() {
        EnrollmentPeriod period = new EnrollmentPeriod(START, END);

        assertThat(period.statusOn(todayAt("2027-02-16T02:00:00Z"))).isEqualTo(PeriodStatus.OPEN);
    }

    @Test
    void isEndedAfterTheEndDate() {
        EnrollmentPeriod period = new EnrollmentPeriod(START, END);

        assertThat(period.statusOn(todayAt("2027-02-16T15:00:00Z"))).isEqualTo(PeriodStatus.ENDED);
        assertThat(period.isOpen(todayAt("2027-02-16T15:00:00Z"))).isFalse();
    }

    @Test
    void isClosedWhenClosedAtIsSetEvenInsideTheDates() {
        EnrollmentPeriod period = new EnrollmentPeriod(START, END);
        ReflectionTestUtils.setField(period, "closedAt", Instant.parse("2027-02-10T12:00:00Z"));

        assertThat(period.statusOn(todayAt("2027-02-11T15:00:00Z"))).isEqualTo(PeriodStatus.CLOSED);
        assertThat(period.isClosed()).isTrue();
        assertThat(period.isOpen(todayAt("2027-02-11T15:00:00Z"))).isFalse();
    }

    @Test
    void rejectsStartAfterEnd() {
        assertThatThrownBy(() -> new EnrollmentPeriod(END, START))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("A data de início deve ser igual ou anterior à data de fim.");
    }

    @Test
    void acceptsStartEqualToEnd() {
        assertThat(new EnrollmentPeriod(START, START).statusOn(START)).isEqualTo(PeriodStatus.OPEN);
    }

    @Test
    void rescheduleChangesTheDates() {
        EnrollmentPeriod period = new EnrollmentPeriod(START, END);

        period.reschedule(START.plusDays(1), END.plusDays(5));

        assertThat(period.getStartDate()).isEqualTo(START.plusDays(1));
        assertThat(period.getEndDate()).isEqualTo(END.plusDays(5));
    }

    @Test
    void rescheduleRejectsStartAfterEnd() {
        EnrollmentPeriod period = new EnrollmentPeriod(START, END);

        assertThatThrownBy(() -> period.reschedule(END, START)).isInstanceOf(BusinessRuleException.class);
        assertThat(period.getStartDate()).isEqualTo(START);
    }

    @Test
    void rescheduleRejectsClosedPeriod() {
        EnrollmentPeriod period = new EnrollmentPeriod(START, END);
        ReflectionTestUtils.setField(period, "closedAt", Instant.parse("2027-02-10T12:00:00Z"));

        assertThatThrownBy(() -> period.reschedule(START, END.plusDays(1)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("O período de matrículas deste semestre já foi encerrado.");
    }

    @Test
    void closeSetsClosedAt() {
        EnrollmentPeriod period = new EnrollmentPeriod(START, END);
        Instant now = Instant.parse("2027-02-10T12:00:00Z");

        period.close(START.plusDays(9), now);

        assertThat(period.getClosedAt()).isEqualTo(now);
        assertThat(period.statusOn(START.plusDays(9))).isEqualTo(PeriodStatus.CLOSED);
    }

    @Test
    void closeBeforeTheStartDateIsRejected() {
        EnrollmentPeriod period = new EnrollmentPeriod(START, END);

        assertThatThrownBy(() -> period.close(START.minusDays(1), Instant.parse("2027-01-31T12:00:00Z")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("O período de matrículas só pode ser encerrado a partir da data de início.");
        assertThat(period.isClosed()).isFalse();
    }

    @Test
    void closingTwiceIsRejected() {
        EnrollmentPeriod period = new EnrollmentPeriod(START, END);
        period.close(START, Instant.parse("2027-02-01T12:00:00Z"));

        assertThatThrownBy(() -> period.close(START, Instant.parse("2027-02-02T12:00:00Z")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("O período de matrículas deste semestre já foi encerrado.");
    }
}
