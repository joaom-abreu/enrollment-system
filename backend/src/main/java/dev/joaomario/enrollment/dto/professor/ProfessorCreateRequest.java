package dev.joaomario.enrollment.dto.professor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfessorCreateRequest(
        @NotBlank(message = "Informe o usuário.")
        @Pattern(regexp = "[a-z0-9._]{3,30}",
                message = "O usuário deve ter de 3 a 30 caracteres: letras minúsculas, números, ponto e sublinhado.")
        String username,

        @NotBlank(message = "Informe a senha.")
        @Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres.")
        String password,

        @NotBlank(message = "Informe o nome.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String name
) {
}
