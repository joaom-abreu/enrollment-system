package dev.joaomario.enrollment.dto.professor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfessorUpdateRequest(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String name,

        @Pattern(regexp = "|.{8,72}", message = "A senha deve ter de 8 a 72 caracteres.")
        String password
) {
}
