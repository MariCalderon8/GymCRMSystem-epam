package com.epam.training.gym.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "training_types")
public class TrainingType {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    protected TrainingType() {}

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

}
