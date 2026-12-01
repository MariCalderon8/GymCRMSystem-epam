package com.epam.training.gym.model;

import java.util.UUID;

public class Trainer extends User{

    private UUID trainerId;
    private TrainingType specialization;

    public Trainer(UUID userId, String firstName, String lastName, String username, String password, boolean active, TrainingType specialization, UUID trainerId) {
        super(userId, firstName, lastName, username, password, active);
        this.specialization = specialization;
        this.trainerId = trainerId;
    }

    public UUID getTrainerId() {
        return trainerId;
    }

    public TrainingType getSpecialization() {
        return specialization;
    }
}
