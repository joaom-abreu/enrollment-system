package dev.joaomario.enrollment.dto.curriculum;

import dev.joaomario.enrollment.model.PeriodStatus;

import java.time.LocalDate;

public record CurriculumSummaryResponse(String id, String semester, LocalDate startDate, LocalDate endDate,
                                        PeriodStatus periodStatus, int offeringCount) {
}
