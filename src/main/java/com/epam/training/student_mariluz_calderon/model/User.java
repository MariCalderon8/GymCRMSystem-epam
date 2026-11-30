package com.epam.training.student_mariluz_calderon.model;

import java.util.UUID;

public abstract class User {

    private UUID userId;
    private String firstName;
    private String lastName;
    private String username;
    private String password;
    private boolean active;

    public User(UUID userId, String firstName, String lastName, String username, String password, boolean active) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.active = active;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
