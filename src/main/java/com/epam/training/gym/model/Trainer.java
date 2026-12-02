package com.epam.training.gym.model;

import java.util.UUID;

public class Trainer extends User{

    private TrainingType specialization;

    public Trainer(UUID userId, String firstName, String lastName, String username, String password, boolean active, TrainingType specialization) {
        super(userId, firstName, lastName, username, password, active);
        this.specialization = specialization;
    }

    public TrainingType getSpecialization() {
        return specialization;
    }
}
