package dev.joaomario.enrollment.dto.course;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CourseRequest(
        @NotBlank(message = "Informe o nome do curso.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String name,

        @NotNull(message = "Informe o número de créditos.")
        @Min(value = 1, message = "O curso deve ter pelo menos 1 crédito.")
        @Max(value = 500, message = "O curso pode ter no máximo 500 créditos.")
        Integer credits
) {
}
