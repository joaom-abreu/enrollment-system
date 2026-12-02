package dev.joaomario.enrollment.model;

import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("secretaries")
public class Secretary extends User {

    protected Secretary() {
    }

    public Secretary(String username, String passwordHash, String name, Instant createdAt) {
        super(username, passwordHash, name, createdAt);
    }

    @Override
    public Role getRole() {
        return Role.SECRETARY;
    }
}
