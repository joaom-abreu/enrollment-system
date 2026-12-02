package dev.joaomario.enrollment.dto.curriculum;

import dev.joaomario.enrollment.model.OfferingStatus;

public record OfferingResponse(String disciplineId, String code, String name, int credits, String professorId,
                               String professorName, OfferingStatus status, long activeEnrollments,
                               long vacancies) {
}
