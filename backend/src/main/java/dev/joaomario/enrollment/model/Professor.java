package dev.joaomario.enrollment.model;

import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("professors")
public class Professor extends User {

    protected Professor() {
    }

    public Professor(String username, String passwordHash, String name, Instant createdAt) {
        super(username, passwordHash, name, createdAt);
    }

    @Override
    public Role getRole() {
        return Role.PROFESSOR;
    }
}
