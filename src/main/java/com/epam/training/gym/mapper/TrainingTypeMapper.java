package com.epam.training.gym.mapper;

import com.epam.training.gym.dto.trainingtype.TrainingTypeResponse;
import com.epam.training.gym.model.TrainingType;
import org.springframework.stereotype.Component;

@Component
public class TrainingTypeMapper {

    public TrainingTypeResponse toResponse(TrainingType trainingType) {
        return new TrainingTypeResponse(trainingType.getId(), trainingType.getName());
    }
}