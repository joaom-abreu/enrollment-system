package dev.joaomario.enrollment.dto.discipline;

public record DisciplineResponse(String id, String code, String name, int credits, String courseId,
                                 String courseName) {
}
