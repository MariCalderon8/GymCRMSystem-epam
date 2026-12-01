package com.epam.training.gym.facade;

import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.Training;
import com.epam.training.gym.model.TrainingType;
import com.epam.training.gym.service.TraineeService;
import com.epam.training.gym.service.TrainerService;
import com.epam.training.gym.service.TrainingService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class GymFacade {

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    public GymFacade(TraineeService traineeService, TrainerService trainerService, TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    // TRAINEE OPERATIONS

    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        return traineeService.create(firstName, lastName, dateOfBirth, address);
    }

    public Trainee findTraineeById(UUID traineeId) {
        return traineeService.findById(traineeId);
    }

    public Trainee findTraineeByUsername(String username) {
        return traineeService.findByUsername(username);
    }

    public List<Trainee> findAllTrainees() {
        return traineeService.findAll();
    }

    public Trainee updateTrainee(UUID traineeId, String firstName, String lastName, LocalDate dateOfBirth, String address, boolean active) {
        return traineeService.update(traineeId, firstName, lastName, dateOfBirth, address, active);
    }

    public void deleteTrainee(UUID traineeId) {
        traineeService.delete(traineeId);
    }

    // TRAINER OPERATIONS

    public Trainer createTrainer(String firstName, String lastName, TrainingType specialization) {
        return trainerService.create(firstName, lastName, specialization);
    }

    public Trainer findTrainerById(UUID trainerId) {
        return trainerService.findById(trainerId);
    }

    public Trainer findTrainerByUsername(String username) {
        return trainerService.findByUsername(username);
    }

    public List<Trainer> findAllTrainers() {
        return trainerService.findAll();
    }

    public Trainer updateTrainer(UUID trainerId, String firstName, String lastName, boolean active) {
        return trainerService.update(trainerId, firstName, lastName, active);
    }


    // TRAINING OPERATIONS

    public Training createTraining(UUID traineeId, UUID trainerId, String trainingName, TrainingType trainingType, LocalDateTime trainingDate, int trainingDuration) {
        return trainingService.create(traineeId, trainerId, trainingName, trainingType, trainingDate, trainingDuration);
    }

    public Training findTrainingById(UUID trainingId) {
        return trainingService.findById(trainingId);
    }

    public List<Training> findAllTrainings() {
        return trainingService.findAll();
    }
}
