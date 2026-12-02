package dev.joaomario.enrollment.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document("billing_notifications")
public class BillingNotification {

    @Id
    private String id;

    private String studentId;
    private String curriculumId;
    private String semester;
    private List<String> disciplineCodes;
    private int totalCredits;
    private BillingReason reason;
    private Instant sentAt;

    protected BillingNotification() {
    }

    public BillingNotification(String studentId, String curriculumId, String semester, List<String> disciplineCodes,
                               int totalCredits, BillingReason reason, Instant sentAt) {
        this.studentId = studentId;
        this.curriculumId = curriculumId;
        this.semester = semester;
        this.disciplineCodes = List.copyOf(disciplineCodes);
        this.totalCredits = totalCredits;
        this.reason = reason;
        this.sentAt = sentAt;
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

    public String getSemester() {
        return semester;
    }

    public List<String> getDisciplineCodes() {
        return disciplineCodes;
    }

    public int getTotalCredits() {
        return totalCredits;
    }

    public BillingReason getReason() {
        return reason;
    }

    public Instant getSentAt() {
        return sentAt;
    }
}
