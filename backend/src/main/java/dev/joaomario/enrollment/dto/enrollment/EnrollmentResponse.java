package dev.joaomario.enrollment.dto.enrollment;

import dev.joaomario.enrollment.model.EnrollmentStatus;
import dev.joaomario.enrollment.model.EnrollmentType;

import java.time.Instant;

public record EnrollmentResponse(String id, String curriculumId, String semester,
                                 EnrolledDisciplineResponse discipline, EnrollmentType type,
                                 EnrollmentStatus status, Instant enrolledAt, Instant cancelledAt) {
}
