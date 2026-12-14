package com.epam.training.gym.dto.trainingtype;

import java.util.UUID;

public record TrainingTypeResponse(
        UUID trainingTypeId,
        String trainingType
) {}
