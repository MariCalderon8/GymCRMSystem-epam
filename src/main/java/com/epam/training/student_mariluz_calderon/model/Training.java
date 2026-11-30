package com.epam.training.student_mariluz_calderon.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Training {

    private UUID ID;
    private UUID traineeId;
    private UUID trainerId;
    private String trainingName;
    private TrainerType trainerType;
    private LocalDateTime trainingDate;
    private int trainingDuration;

    public Training(UUID ID, UUID traineeId, UUID trainerId, String trainingName, TrainerType trainerType, LocalDateTime trainingDate, int trainingDuration) {
        this.ID = ID;
        this.traineeId = traineeId;
        this.trainerId = trainerId;
        this.trainingName = trainingName;
        this.trainerType = trainerType;
        this.trainingDate = trainingDate;
        this.trainingDuration = trainingDuration;
    }

    public UUID getID() {
        return ID;
    }

    public UUID getTraineeId() {
        return traineeId;
    }

    public UUID getTrainerId() {
        return trainerId;
    }

    public String getTrainingName() {
        return trainingName;
    }

    public TrainerType getTrainerType() {
        return trainerType;
    }

    public LocalDateTime getTrainingDate() {
        return trainingDate;
    }

    public int getTrainingDuration() {
        return trainingDuration;
    }
}
