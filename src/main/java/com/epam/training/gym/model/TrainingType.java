package com.epam.training.gym.model;

import java.util.UUID;

public class TrainingType {

    private UUID ID;
    private String name;

    public TrainingType(UUID ID, String name) {
        this.ID = ID;
        this.name = name;
    }

    public UUID getID() {
        return ID;
    }

    public String getName() {
        return name;
    }

}
