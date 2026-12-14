package com.epam.training.gym.dto.trainer;

import com.epam.training.gym.dto.trainee.TraineeSummaryResponse;
import com.epam.training.gym.dto.trainingtype.TrainingTypeResponse;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

public record TrainerProfileResponse(
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String username,

        String firstName,
        String lastName,
        TrainingTypeResponse specialization,
        boolean isActive,
        List<TraineeSummaryResponse> traineesList
) {}