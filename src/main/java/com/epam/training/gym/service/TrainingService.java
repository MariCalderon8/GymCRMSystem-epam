package com.epam.training.gym.service;

import com.epam.training.gym.dao.TrainingDao;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.Training;
import com.epam.training.gym.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class TrainingService {

    private final TrainingDao trainingDao;
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingTypeService trainingTypeService;

    private static final Logger LOGGER = LoggerFactory.getLogger(TrainingService.class.getName());

    public TrainingService(TrainingDao trainingDao, TraineeService traineeService, TrainerService trainerService, TrainingTypeService trainingTypeService) {
        this.trainingDao = trainingDao;
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingTypeService = trainingTypeService;
    }

    @Transactional
    public Training create(UUID traineeId, UUID trainerId, String name, UUID trainingTypeId, LocalDateTime date, int duration) {

        if (name == null || name.isBlank()) {
            LOGGER.warn("Training name is required");
            throw new IllegalArgumentException("Training name is required");
        }

        if (date == null) {
            LOGGER.warn("Training date is required");
            throw new IllegalArgumentException("Training date is required");
        }

        if (duration <= 0) {
            LOGGER.warn("Training duration must be positive");
            throw new IllegalArgumentException("Training duration must be positive");
        }

        if (trainingTypeId == null) {
            LOGGER.warn("Training type is required");
            throw new IllegalArgumentException("Training type is required");
        }

        Trainee trainee = traineeService.findById(traineeId);
        Trainer trainer = trainerService.findById(trainerId);
        TrainingType trainingType = trainingTypeService.findById(trainingTypeId);

        Training training = new Training(trainee, trainer, name, trainingType, date, duration);

        Training created = trainingDao.create(training);

        LOGGER.info("Training registered for persistence. ID: {}", created.getId());

        return created;
    }

    @Transactional
    public Training create(String traineeUsername, String trainerUsername, String name, LocalDateTime date, int duration) {
        validateTrainingDetails(name, date, duration);
        Trainee trainee = traineeService.findByUsername(traineeUsername);
        Trainer trainer = trainerService.findByUsername(trainerUsername);
        return persistTraining(trainee, trainer, name, trainer.getSpecialization(), date, duration);
    }

    @Transactional(readOnly = true)
    public Training findById(UUID id) {
        return trainingDao.findById(id).orElseThrow(() -> {
            LOGGER.warn("Training not found");
            return new NoSuchElementException("Training not found");
        });
    }

    @Transactional(readOnly = true)
    public List<Training> findAll() {
        return trainingDao.findAll();
    }

    @Transactional(readOnly = true)
    public List<Training> findTraineeTrainings(String username, LocalDate fromDate, LocalDate toDate, String trainerName, String trainingType) {
        validateCriteria(username, fromDate, toDate);
        return trainingDao.findTraineeTrainings(username, fromDate, toDate, trainerName, trainingType);
    }

    @Transactional(readOnly = true)
    public List<Training> findTrainerTrainings(String username, LocalDate fromDate, LocalDate toDate, String traineeName) {
        validateCriteria(username, fromDate, toDate);
        return trainingDao.findTrainerTrainings(username, fromDate, toDate, traineeName);
    }

    private void validateCriteria(String username, LocalDate fromDate, LocalDate toDate) {

        if (username == null || username.isBlank()) {
            LOGGER.warn("Username is required");
            throw new IllegalArgumentException("Username is required");
        }

        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            LOGGER.warn("Invalid date range");
            throw new IllegalArgumentException("Invalid date range");
        }
    }

    private void validateTrainingDetails(String name, LocalDateTime date, int duration) {

        if (name == null || name.isBlank()) {
            LOGGER.warn("Training name is required");
            throw new IllegalArgumentException("Training name is required");
        }

        if (date == null) {
            LOGGER.warn("Training date is required");
            throw new IllegalArgumentException("Training date is required");
        }

        if (duration <= 0) {
            LOGGER.warn("Training duration must be positive");
            throw new IllegalArgumentException("Training duration must be positive");
        }
    }

    private Training persistTraining(Trainee trainee, Trainer trainer, String name, TrainingType trainingType, LocalDateTime date, int duration) {
        Training training = new Training(trainee, trainer, name, trainingType, date, duration);
        Training created = trainingDao.create(training);
        LOGGER.info("Training registered for persistence. ID: {}", created.getId());
        return created;
    }

}
