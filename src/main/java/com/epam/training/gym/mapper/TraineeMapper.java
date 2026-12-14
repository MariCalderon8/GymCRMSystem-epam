package com.epam.training.gym.mapper;

import com.epam.training.gym.dto.common.RegistrationResponse;
import com.epam.training.gym.dto.trainee.TraineeProfileResponse;
import com.epam.training.gym.dto.trainee.TraineeTrainingResponse;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Training;
import com.epam.training.gym.model.User;
import org.springframework.stereotype.Component;

@Component
public class TraineeMapper {

    private final TrainerMapper trainerMapper;

    public TraineeMapper(TrainerMapper trainerMapper) {
        this.trainerMapper = trainerMapper;
    }

    public RegistrationResponse toRegistrationResponse(Trainee trainee) {
        User user = trainee.getUser();
        return new RegistrationResponse(user.getUsername(), user.getPassword());
    }

    /**
     * Maps the trainee and its assigned trainers.
     * Username is exposed only when required by the contract.
     */
    public TraineeProfileResponse toProfile(Trainee trainee, boolean includeUsername) {

        User user = trainee.getUser();

        return new TraineeProfileResponse(
                includeUsername ? user.getUsername() : null,
                user.getFirstName(),
                user.getLastName(),
                trainee.getDateOfBirth(),
                trainee.getAddress(),
                user.isActive(),
                trainee.getTrainers().stream()
                        .map(trainerMapper::toSummary)
                        .toList()
        );
    }

    public TraineeTrainingResponse toTrainingResponse(Training training) {

        User trainer = training.getTrainer().getUser();

        return new TraineeTrainingResponse(
                training.getTrainingName(),
                training.getTrainingDate().toLocalDate(),
                training.getTrainingType().getName(),
                training.getTrainingDuration(),
                trainer.getFirstName() + " " + trainer.getLastName()
        );
    }
}