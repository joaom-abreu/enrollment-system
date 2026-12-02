package dev.joaomario.enrollment.dto.curriculum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record CurriculumCreateRequest(
        @NotBlank(message = "Informe o semestre.")
        @Pattern(regexp = "\\d{4}/[12]", message = "O semestre deve estar no formato AAAA/1 ou AAAA/2.")
        String semester,

        @NotNull(message = "Informe a data de início.")
        LocalDate startDate,

        @NotNull(message = "Informe a data de fim.")
        LocalDate endDate
) {
}
