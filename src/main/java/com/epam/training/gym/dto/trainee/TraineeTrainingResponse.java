package com.epam.training.gym.dto.trainee;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public record TraineeTrainingResponse(
        String trainingName,

        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate trainingDate,

        String trainingType,
        int trainingDuration,
        String trainerName
) {}
