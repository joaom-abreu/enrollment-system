package dev.joaomario.enrollment.dto.curriculum;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PeriodRequest(
        @NotNull(message = "Informe a data de início.")
        LocalDate startDate,

        @NotNull(message = "Informe a data de fim.")
        LocalDate endDate
) {
}
