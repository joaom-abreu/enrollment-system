package dev.joaomario.enrollment.model;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("students")
public class Student extends User {

    @Indexed(unique = true)
    private String registrationNumber;

    private String courseId;

    protected Student() {
    }

    public Student(String username, String passwordHash, String name, Instant createdAt,
                   String registrationNumber, String courseId) {
        super(username, passwordHash, name, createdAt);
        this.registrationNumber = registrationNumber;
        this.courseId = courseId;
    }

    @Override
    public Role getRole() {
        return Role.STUDENT;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }
}
