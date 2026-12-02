package dev.joaomario.enrollment.dto.roster;

import dev.joaomario.enrollment.model.EnrollmentStatus;
import dev.joaomario.enrollment.model.EnrollmentType;

public record RosterEntryResponse(String studentId, String name, String registrationNumber, String courseName,
                                  EnrollmentType type, EnrollmentStatus status) {
}
