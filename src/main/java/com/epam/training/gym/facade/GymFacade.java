package com.epam.training.gym.facade;

import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.Training;
import com.epam.training.gym.model.TrainingType;
import com.epam.training.gym.service.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class GymFacade {

    private final UserService userService;
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final TrainingTypeService trainingTypeService;
    private final AuthenticationService authenticationService;

    public GymFacade(UserService userService, TraineeService traineeService, TrainerService trainerService, TrainingService trainingService, TrainingTypeService trainingTypeService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        this.trainingTypeService = trainingTypeService;
        this.authenticationService = authenticationService;
    }

    // AUTHENTICATION

    public boolean login(String username, String password) {
        return authenticationService.login(username, password);
    }

    public void logout() {
        authenticationService.logout();
    }

    public boolean isAuthenticated() {
        return authenticationService.isAuthenticated();
    }

    public String getLoggedInUsername() {
        return authenticationService.getLoggedInUsername();
    }

    // USER OPERATIONS

    public void changePassword(String username, String oldPassword, String newPassword) {
        authenticationService.requireAuthentication();
        userService.changePassword(username, oldPassword, newPassword);
    }

    // TRAINEE OPERATIONS

    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        return traineeService.create(firstName, lastName, dateOfBirth, address);
    }

    public Trainee findTraineeById(UUID traineeId) {
        authenticationService.requireAuthentication();
        return traineeService.findById(traineeId);
    }

    public Trainee findTraineeByUsername(String username) {
        authenticationService.requireAuthentication();
        return traineeService.findByUsername(username);
    }

    public Trainee findTraineeProfile(String username) {
        authenticationService.requireAuthentication();
        return traineeService.findProfileByUsername(username);
    }

    public List<Trainee> findAllTrainees() {
        authenticationService.requireAuthentication();
        return traineeService.findAll();
    }

    public Trainee updateTrainee(UUID traineeId, String firstName, String lastName, LocalDate dateOfBirth, String address, boolean active) {
        authenticationService.requireAuthentication();
        return traineeService.update(traineeId, firstName, lastName, dateOfBirth, address, active);
    }

    @Transactional
    public Trainee updateTrainee(String username, String firstName, String lastName, LocalDate dateOfBirth, String address, boolean active) {
        authenticationService.requireAuthentication();
        Trainee trainee = traineeService.findProfileByUsername(username);
        return traineeService.update(trainee.getId(), firstName, lastName, dateOfBirth, address, active);
    }

    public void deleteTrainee(String username) {
        authenticationService.requireAuthentication();
        Trainee trainee = traineeService.findByUsername(username);
        boolean deletingLoggedUser = trainee.getUser().getUsername().equals(authenticationService.getLoggedInUsername());
        traineeService.delete(username);

        if (deletingLoggedUser) {
            authenticationService.logout();
        }
    }

    @Transactional
    public void changeTraineeStatus(String username, boolean active) {
        authenticationService.requireAuthentication();
        traineeService.findByUsername(username);
        userService.changeActiveStatus(username, active);
    }

    // TRAINER OPERATIONS

    public Trainer createTrainer(String firstName, String lastName, UUID specializationId) {
        return trainerService.create(firstName, lastName, specializationId);
    }

    public Trainer findTrainerById(UUID trainerId) {
        authenticationService.requireAuthentication();
        return trainerService.findById(trainerId);
    }

    public Trainer findTrainerByUsername(String username) {
        authenticationService.requireAuthentication();
        return trainerService.findByUsername(username);
    }

    public List<Trainer> findAllTrainers() {
        authenticationService.requireAuthentication();
        return trainerService.findAll();
    }

    public Trainer updateTrainer(UUID trainerId, String firstName, String lastName, boolean active, UUID specializationId) {
        authenticationService.requireAuthentication();
        return trainerService.update(trainerId, firstName, lastName, active, specializationId);
    }

    public List<Trainee> findAssignedTrainees(UUID trainerId) {
        authenticationService.requireAuthentication();
        return traineeService.findAssignedTrainees(trainerId);
    }

    @Transactional
    public Trainer updateTrainer(String username, String firstName, String lastName, boolean active) {
        authenticationService.requireAuthentication();
        Trainer trainer = trainerService.findByUsername(username);
        return trainerService.update(trainer.getId(), firstName, lastName, active, trainer.getSpecialization().getId());
    }

    @Transactional
    public void changeTrainerStatus(String username, boolean active) {
        authenticationService.requireAuthentication();
        trainerService.findByUsername(username);
        userService.changeActiveStatus(username, active);
    }

    // TRAINING OPERATIONS

    public Training createTraining(UUID traineeId, UUID trainerId, String trainingName, UUID trainingTypeId, LocalDateTime trainingDate, int trainingDuration) {
        authenticationService.requireAuthentication();
        return trainingService.create(traineeId, trainerId, trainingName, trainingTypeId, trainingDate, trainingDuration);
    }

    public Training createTraining(String traineeUsername, String trainerUsername, String trainingName, LocalDateTime trainingDate, int trainingDuration) {
        authenticationService.requireAuthentication();
        return trainingService.create(traineeUsername, trainerUsername, trainingName, trainingDate, trainingDuration);
    }

    public Training findTrainingById(UUID trainingId) {
        authenticationService.requireAuthentication();
        return trainingService.findById(trainingId);
    }

    public List<Training> findAllTrainings() {
        authenticationService.requireAuthentication();
        return trainingService.findAll();
    }

    public List<Training> findTraineeTrainings(String username, LocalDate fromDate, LocalDate toDate, String trainerName, String trainingType) {
        authenticationService.requireAuthentication();
        return trainingService.findTraineeTrainings(username, fromDate, toDate, trainerName, trainingType);
    }

    public List<Training> findTrainerTrainings(String username, LocalDate fromDate, LocalDate toDate, String traineeName) {
        authenticationService.requireAuthentication();
        return trainingService.findTrainerTrainings(username, fromDate, toDate, traineeName);
    }

    // TRAINING TYPE OPERATIONS

    public TrainingType findTrainingTypeById(UUID id) {
        authenticationService.requireAuthentication();
        return trainingTypeService.findById(id);
    }

    public TrainingType findTrainingTypeByName(String name) {
        authenticationService.requireAuthentication();
        return trainingTypeService.findByName(name);
    }

    public List<TrainingType> findAllTrainingTypes() {
        authenticationService.requireAuthentication();
        return trainingTypeService.findAll();
    }

    public List<Trainer> findUnassignedTrainers(String username) {
        authenticationService.requireAuthentication();
        return traineeService.findUnassignedTrainers(username);
    }

    public List<Trainer> updateTraineeTrainers(String username, List<String> trainerUsernames) {
        authenticationService.requireAuthentication();
        return traineeService.updateTrainers(username, trainerUsernames);
    }
}
