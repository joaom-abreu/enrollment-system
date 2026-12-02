package dev.joaomario.enrollment.dto.student;

public record StudentResponse(String id, String username, String name, String registrationNumber, String courseId,
                              String courseName) {
}
