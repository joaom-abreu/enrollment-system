package dev.joaomario.enrollment.model;

import dev.joaomario.enrollment.exception.BusinessRuleException;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("enrollments")
public class Enrollment {

    private static final String NOT_ACTIVE_MESSAGE = "Esta matrícula não está ativa.";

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
        return status == EnrollmentStatus.ACTIVE;
    }

    public boolean belongsTo(String studentId) {
        return this.studentId.equals(studentId);
    }

    public void cancel(Instant now) {
        requireActive();
        status = EnrollmentStatus.CANCELLED;
        cancelledAt = now;
    }

    public void confirm() {
        requireActive();
        status = EnrollmentStatus.CONFIRMED;
    }

    public void markDisciplineCancelled() {
        requireActive();
        status = EnrollmentStatus.DISCIPLINE_CANCELLED;
    }

    private void requireActive() {
        if (!isActive()) {
            throw new BusinessRuleException(NOT_ACTIVE_MESSAGE);
        }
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
