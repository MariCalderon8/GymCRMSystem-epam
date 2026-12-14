package com.epam.training.gym.mapper;

import com.epam.training.gym.dto.common.RegistrationResponse;
import com.epam.training.gym.dto.trainee.TraineeSummaryResponse;
import com.epam.training.gym.dto.trainer.TrainerProfileResponse;
import com.epam.training.gym.dto.trainer.TrainerSummaryResponse;
import com.epam.training.gym.dto.trainer.TrainerTrainingResponse;
import com.epam.training.gym.dto.trainingtype.TrainingTypeResponse;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.Training;
import com.epam.training.gym.model.TrainingType;
import com.epam.training.gym.model.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TrainerMapper {

    public TrainerSummaryResponse toSummary(Trainer trainer) {

        User user = trainer.getUser();

        return new TrainerSummaryResponse(
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                toSpecializationResponse(trainer.getSpecialization())
        );
    }

    public RegistrationResponse toRegistrationResponse(Trainer trainer) {
        User user = trainer.getUser();
        return new RegistrationResponse(user.getUsername(), user.getPassword());
    }

    public TrainerProfileResponse toProfile(Trainer trainer, List<Trainee> trainees, boolean includeUsername) {
        User user = trainer.getUser();
        return new TrainerProfileResponse(
                includeUsername ? user.getUsername() : null,
                user.getFirstName(),
                user.getLastName(),
                toSpecializationResponse(trainer.getSpecialization()),
                user.isActive(),
                trainees.stream()
                        .map(this::toTraineeSummary)
                        .toList()
        );
    }

    public TrainerTrainingResponse toTrainingResponse(Training training) {
        User trainee = training.getTrainee().getUser();
        return new TrainerTrainingResponse(
                training.getTrainingName(),
                training.getTrainingDate().toLocalDate(),
                training.getTrainingType().getName(),
                training.getTrainingDuration(),
                trainee.getFirstName() + " " + trainee.getLastName()
        );
    }

    private TraineeSummaryResponse toTraineeSummary(Trainee trainee) {
        User user = trainee.getUser();
        return new TraineeSummaryResponse(user.getUsername(), user.getFirstName(), user.getLastName());
    }

    private TrainingTypeResponse toSpecializationResponse(TrainingType specialization) {
        return new TrainingTypeResponse(
                specialization.getId(),
                specialization.getName()
        );
    }
}