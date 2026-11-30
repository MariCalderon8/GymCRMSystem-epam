package com.epam.training.gym.model;

import java.util.UUID;

public class Trainer extends User{

    private UUID trainerId;
    private TrainerType specialization;

    public Trainer(UUID userId, String firstName, String lastName, String username, String password, boolean active, TrainerType specialization, UUID trainerId) {
        super(userId, firstName, lastName, username, password, active);
        this.specialization = specialization;
        this.trainerId = trainerId;
    }

    public UUID getTrainerId() {
        return trainerId;
    }

    public TrainerType getSpecialization() {
        return specialization;
    }
}
