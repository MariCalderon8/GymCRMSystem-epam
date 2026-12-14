package com.epam.training.gym.mapper;

import com.epam.training.gym.dto.trainer.TrainerSummaryResponse;
import com.epam.training.gym.dto.trainingtype.TrainingTypeResponse;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.TrainingType;
import com.epam.training.gym.model.User;
import org.springframework.stereotype.Component;

@Component
public class TrainerMapper {

    /**
     * Maps a trainer to the summary required
     * by trainee profiles and trainer lists.
     */
    public TrainerSummaryResponse toSummary(Trainer trainer) {

        User user = trainer.getUser();
        TrainingType specialization = trainer.getSpecialization();

        return new TrainerSummaryResponse(
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                new TrainingTypeResponse(specialization.getId(), specialization.getName())
        );
    }
}
