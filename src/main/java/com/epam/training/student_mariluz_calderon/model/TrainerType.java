package com.epam.training.student_mariluz_calderon.model;

import java.util.UUID;

public class TrainerType {

    private UUID ID;
    private String name;

    public TrainerType(UUID ID, String name) {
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
