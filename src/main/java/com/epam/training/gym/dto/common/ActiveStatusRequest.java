package com.epam.training.gym.dto.common;

import jakarta.validation.constraints.NotNull;

public record ActiveStatusRequest(
        @NotNull Boolean isActive
) {}