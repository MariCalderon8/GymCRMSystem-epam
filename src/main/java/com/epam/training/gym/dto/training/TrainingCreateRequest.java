package com.epam.training.gym.dto.training;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TrainingCreateRequest(
        @NotBlank String traineeUsername,
        @NotBlank String trainerUsername,
        @NotBlank @Size(max = 255) String trainingName,
        @NotNull LocalDate trainingDate,
        @NotNull @Positive Integer trainingDuration
) {}