package com.epam.training.gym.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(
        name = "trainee_trainers",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"trainee_id", "trainer_id"}
        )
)
public class TraineeTrainer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trainee_id", nullable = false)
    private Trainee trainee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trainer_id", nullable = false)
    private Trainer trainer;

    protected TraineeTrainer() {
    }

    public TraineeTrainer(Trainee trainee, Trainer trainer) {
        this.trainee = trainee;
        this.trainer = trainer;
    }

    public Trainee getTrainee(){
        return this.trainee;
    }

    public Trainer getTrainer(){
        return this.trainer;
    }
}
