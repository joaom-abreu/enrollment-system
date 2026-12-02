package dev.joaomario.enrollment.model;

import java.time.Instant;
import java.time.LocalDate;

public class EnrollmentPeriod {

    private LocalDate startDate;
    private LocalDate endDate;
    private Instant closedAt;

    protected EnrollmentPeriod() {
    }

    public EnrollmentPeriod(LocalDate startDate, LocalDate endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public PeriodStatus statusOn(LocalDate today) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public boolean isOpen(LocalDate today) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public boolean isClosed() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void reschedule(LocalDate startDate, LocalDate endDate) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void close(LocalDate today, Instant now) {
        throw new UnsupportedOperationException("Não implementado");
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
