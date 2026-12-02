package dev.joaomario.enrollment.dto.discipline;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DisciplineRequest(
        @NotBlank(message = "Informe o código da disciplina.")
        @Pattern(regexp = "[A-Za-z0-9-]{2,10}",
                message = "O código deve ter de 2 a 10 caracteres: letras, números e hífen.")
        String code,

        @NotBlank(message = "Informe o nome da disciplina.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String name,

        @NotNull(message = "Informe o número de créditos.")
        @Min(value = 1, message = "A disciplina deve ter pelo menos 1 crédito.")
        @Max(value = 20, message = "A disciplina pode ter no máximo 20 créditos.")
        Integer credits,

        @NotBlank(message = "Escolha o curso.")
        String courseId
) {
}
