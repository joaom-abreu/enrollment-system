package dev.joaomario.enrollment.dto.curriculum;

import dev.joaomario.enrollment.model.PeriodStatus;

import java.time.Instant;
import java.time.LocalDate;

public record PeriodResponse(LocalDate startDate, LocalDate endDate, PeriodStatus status, Instant closedAt) {
}
