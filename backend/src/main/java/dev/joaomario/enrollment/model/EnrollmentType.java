package dev.joaomario.enrollment.model;

public enum EnrollmentType {
    MANDATORY(4),
    OPTIONAL(2);

    private final int maxPerSemester;

    EnrollmentType(int maxPerSemester) {
        this.maxPerSemester = maxPerSemester;
    }

    public int getMaxPerSemester() {
        return maxPerSemester;
    }
}
