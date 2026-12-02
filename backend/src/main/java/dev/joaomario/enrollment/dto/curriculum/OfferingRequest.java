package dev.joaomario.enrollment.dto.curriculum;

import jakarta.validation.constraints.NotBlank;

public record OfferingRequest(
        @NotBlank(message = "Escolha a disciplina.")
        String disciplineId,

        @NotBlank(message = "Escolha o professor.")
        String professorId
) {
}
