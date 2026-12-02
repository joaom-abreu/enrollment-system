package dev.joaomario.enrollment.model;

import dev.joaomario.enrollment.exception.BusinessRuleException;

import java.time.Instant;
import java.time.LocalDate;

public class EnrollmentPeriod {

    private static final String INVALID_RANGE_MESSAGE = "A data de início deve ser igual ou anterior à data de fim.";
    private static final String CLOSED_MESSAGE = "O período de matrículas deste semestre já foi encerrado.";
    private static final String NOT_STARTED_MESSAGE =
            "O período de matrículas só pode ser encerrado a partir da data de início.";

    private LocalDate startDate;
    private LocalDate endDate;
    private Instant closedAt;

    protected EnrollmentPeriod() {
    }

    public EnrollmentPeriod(LocalDate startDate, LocalDate endDate) {
        requireValidRange(startDate, endDate);
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public PeriodStatus statusOn(LocalDate today) {
        if (isClosed()) {
            return PeriodStatus.CLOSED;
        }
        if (today.isBefore(startDate)) {
            return PeriodStatus.SCHEDULED;
        }
        if (today.isAfter(endDate)) {
            return PeriodStatus.ENDED;
        }
        return PeriodStatus.OPEN;
    }

    public boolean isOpen(LocalDate today) {
        return statusOn(today) == PeriodStatus.OPEN;
    }

    public boolean isClosed() {
        return closedAt != null;
    }

    public void reschedule(LocalDate startDate, LocalDate endDate) {
        if (isClosed()) {
            throw new BusinessRuleException(CLOSED_MESSAGE);
        }
        requireValidRange(startDate, endDate);
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public void close(LocalDate today, Instant now) {
        if (isClosed()) {
            throw new BusinessRuleException(CLOSED_MESSAGE);
        }
        if (today.isBefore(startDate)) {
            throw new BusinessRuleException(NOT_STARTED_MESSAGE);
        }
        closedAt = now;
    }

    private static void requireValidRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new BusinessRuleException(INVALID_RANGE_MESSAGE);
        }
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Instant getClosedAt() {
        return closedAt;
    }
}
