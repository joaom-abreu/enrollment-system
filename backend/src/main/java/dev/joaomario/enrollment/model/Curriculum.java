package dev.joaomario.enrollment.model;

import dev.joaomario.enrollment.exception.BusinessRuleException;
import dev.joaomario.enrollment.exception.NotFoundException;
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

    private static final String CLOSED_MESSAGE = "O currículo deste semestre já foi encerrado.";
    private static final String DUPLICATE_OFFERING_MESSAGE = "Esta disciplina já está ofertada neste semestre.";
    private static final String OFFERING_NOT_FOUND_MESSAGE = "Esta disciplina não está ofertada neste semestre.";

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
        requireNotClosed();
        if (findOffering(disciplineId).isPresent()) {
            throw new BusinessRuleException(DUPLICATE_OFFERING_MESSAGE);
        }
        offerings.add(new Offering(disciplineId, professorId));
    }

    public void removeOffering(String disciplineId) {
        requireNotClosed();
        Offering offering = findOffering(disciplineId)
                .orElseThrow(() -> new NotFoundException(OFFERING_NOT_FOUND_MESSAGE));
        offerings.remove(offering);
    }

    public Optional<Offering> findOffering(String disciplineId) {
        return offerings.stream()
                .filter(offering -> offering.getDisciplineId().equals(disciplineId))
                .findFirst();
    }

    public boolean isEnrollmentOpen(LocalDate today) {
        return enrollmentPeriod.isOpen(today);
    }

    public boolean isClosed() {
        return enrollmentPeriod.isClosed();
    }

    public void closeEnrollment(Map<String, Long> activeEnrollmentsByDiscipline, LocalDate today, Instant now) {
        enrollmentPeriod.close(today, now);
        for (Offering offering : offerings) {
            offering.confirmOrCancel(activeEnrollmentsByDiscipline.getOrDefault(offering.getDisciplineId(), 0L));
        }
    }

    private void requireNotClosed() {
        if (isClosed()) {
            throw new BusinessRuleException(CLOSED_MESSAGE);
        }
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
