package com.epam.training.gym.dto.trainee;

import com.epam.training.gym.dto.trainer.TrainerSummaryResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;
import java.util.List;

public record TraineeProfileResponse(

        // Username is included only in the update response.
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String username,

        String firstName,
        String lastName,

        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate dateOfBirth,

        String address,
        boolean isActive,
        List<TrainerSummaryResponse> trainersList
) {}