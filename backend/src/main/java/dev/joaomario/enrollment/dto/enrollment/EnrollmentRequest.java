package dev.joaomario.enrollment.dto.enrollment;

import dev.joaomario.enrollment.model.EnrollmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EnrollmentRequest(
        @NotBlank(message = "Informe o currículo.")
        String curriculumId,

        @NotBlank(message = "Escolha a disciplina.")
        String disciplineId,

        @NotNull(message = "Escolha o tipo da matrícula.")
        EnrollmentType type
) {
}
