package com.epam.training.gym.dto.trainee;

import com.epam.training.gym.dto.trainer.TrainerUsernameRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record TrainerListRequest(
        @NotNull
        List<@NotNull @Valid TrainerUsernameRequest> trainersList
) {}
