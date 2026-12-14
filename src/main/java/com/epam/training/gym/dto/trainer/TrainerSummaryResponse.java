package com.epam.training.gym.dto.trainer;

import com.epam.training.gym.dto.trainingtype.TrainingTypeResponse;

public record TrainerSummaryResponse(
        String username,
        String firstName,
        String lastName,
        TrainingTypeResponse specialization
) {}
