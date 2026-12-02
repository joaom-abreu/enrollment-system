package dev.joaomario.enrollment.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Document("curricula")
public class Curriculum {

    @Id
    private String id;

    @Indexed(unique = true)
    private String semester;

    private EnrollmentPeriod enrollmentPeriod;
    private List<Offering> offerings = new ArrayList<>();
    private Instant createdAt;

    protected Curriculum() {
    }

    public Curriculum(String semester, EnrollmentPeriod enrollmentPeriod, Instant createdAt) {
        this.semester = semester;
        this.enrollmentPeriod = enrollmentPeriod;
        this.createdAt = createdAt;
    }

    public void addOffering(String disciplineId, String professorId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void removeOffering(String disciplineId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Optional<Offering> findOffering(String disciplineId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public boolean isEnrollmentOpen(LocalDate today) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public boolean isClosed() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void closeEnrollment(Map<String, Long> activeEnrollmentsByDiscipline, LocalDate today, Instant now) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public String getId() {
        return id;
    }

    public String getSemester() {
        return semester;
    }

    public EnrollmentPeriod getEnrollmentPeriod() {
        return enrollmentPeriod;
    }

    public List<Offering> getOfferings() {
        return List.copyOf(offerings);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
