package dev.joaomario.enrollment.dto.curriculum;

public record CloseResultResponse(String semester, long activeOfferings, long cancelledOfferings,
                                  int notifiedStudents) {
}
