package dev.joaomario.enrollment.model;

public class Offering {

    public static final int MAX_STUDENTS = 60;
    public static final int MIN_STUDENTS = 3;

    private String disciplineId;
    private String professorId;
    private OfferingStatus status;

    protected Offering() {
    }

    public Offering(String disciplineId, String professorId) {
        this.disciplineId = disciplineId;
        this.professorId = professorId;
        this.status = OfferingStatus.OPEN;
    }

    public boolean hasVacancy(long activeEnrollments) {
        return status == OfferingStatus.OPEN && activeEnrollments < MAX_STUDENTS;
    }

    public void confirmOrCancel(long activeEnrollments) {
        status = activeEnrollments >= MIN_STUDENTS ? OfferingStatus.ACTIVE : OfferingStatus.CANCELLED;
    }

    public boolean isTaughtBy(String professorId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public String getDisciplineId() {
        return disciplineId;
    }

    public String getProfessorId() {
        return professorId;
    }

    public OfferingStatus getStatus() {
        return status;
    }
}
