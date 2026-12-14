package com.epam.training.gym.dto.trainer;


import jakarta.validation.constraints.NotBlank;

public record TrainerUsernameRequest(
        @NotBlank String username
) {}
