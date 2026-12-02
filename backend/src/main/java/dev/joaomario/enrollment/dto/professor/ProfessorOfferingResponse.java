package dev.joaomario.enrollment.dto.professor;

import dev.joaomario.enrollment.model.OfferingStatus;

public record ProfessorOfferingResponse(String curriculumId, String semester, String disciplineId, String code,
                                        String name, OfferingStatus status, long activeEnrollments) {
}
