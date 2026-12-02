package dev.joaomario.enrollment.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("enrollments")
public class Enrollment {

    @Id
    private String id;

    private String studentId;
    private String curriculumId;
    private String disciplineId;
    private EnrollmentType type;
    private EnrollmentStatus status;
    private Instant enrolledAt;
    private Instant cancelledAt;

    protected Enrollment() {
    }

    public Enrollment(String studentId, String curriculumId, String disciplineId, EnrollmentType type,
                      Instant enrolledAt) {
        this.studentId = studentId;
        this.curriculumId = curriculumId;
        this.disciplineId = disciplineId;
        this.type = type;
        this.status = EnrollmentStatus.ACTIVE;
        this.enrolledAt = enrolledAt;
    }

    public boolean isActive() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public boolean belongsTo(String studentId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void cancel(Instant now) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void confirm() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void markDisciplineCancelled() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public String getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCurriculumId() {
        return curriculumId;
    }

    public String getDisciplineId() {
        return disciplineId;
    }

    public EnrollmentType getType() {
        return type;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public Instant getEnrolledAt() {
        return enrolledAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }
}
