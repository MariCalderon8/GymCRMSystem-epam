package com.epam.training.gym.model;

import java.time.LocalDate;
import java.util.UUID;

public class Trainee extends User{

    private LocalDate dateOfBirth;
    private String address;

    public Trainee(UUID userId, String firstName, String lastName, String username, String password, boolean active, LocalDate dateOfBirth, String address) {
        super(userId, firstName, lastName, username, password, active);
        this.dateOfBirth = dateOfBirth;
        this.address = address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getAddress() {
        return address;
    }
}
