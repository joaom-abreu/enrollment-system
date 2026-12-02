package dev.joaomario.enrollment.dto.student;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudentCreateRequest(
        @NotBlank(message = "Informe o usuário.")
        @Pattern(regexp = "[a-z0-9._]{3,30}",
                message = "O usuário deve ter de 3 a 30 caracteres: letras minúsculas, números, ponto e sublinhado.")
        String username,

        @NotBlank(message = "Informe a senha.")
        @Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres.")
        String password,

        @NotBlank(message = "Informe o nome.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String name,

        @NotBlank(message = "Informe o número de matrícula.")
        @Pattern(regexp = "\\d{1,20}", message = "O número de matrícula deve ter até 20 dígitos, só números.")
        String registrationNumber,

        @NotBlank(message = "Escolha o curso.")
        String courseId
) {
}
