package com.epam.training.gym.service;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.dao.TrainingDao;
import com.epam.training.gym.model.Training;
import com.epam.training.gym.model.TrainingType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class TrainingService {

    private TrainingDao trainingDao;
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;

    private static final Logger LOGGER = Logger.getLogger(TrainingService.class.getName());


    @Autowired
    public void setTrainingDao(TrainingDao trainingDao) {
        this.trainingDao = trainingDao;
    }

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    public Training create(UUID traineeId, UUID trainerId, String trainingName, TrainingType trainingType, LocalDateTime trainingDate, int trainingDuration) {

        if (traineeDao.findById(traineeId).isEmpty()) {
            LOGGER.log(Level.WARNING, "Training creation rejected. Trainee not found: {0}", traineeId);
            throw new NoSuchElementException("Trainee not found");
        }

        if (trainerDao.findById(trainerId).isEmpty()) {
            LOGGER.log(Level.WARNING, "Training creation rejected. Trainer not found: {0}", trainerId);
            throw new NoSuchElementException("Trainer not found");
        }

        if (trainingName == null || trainingName.isBlank()) {
            LOGGER.warning("Training creation rejected. Training name is required");
            throw new IllegalArgumentException("Training name is required");
        }

        if (trainingType == null){
            LOGGER.warning("Training creation rejected. Training type is required");
            throw new IllegalArgumentException("Training type is required");
        }

        if (trainingDate == null){
            LOGGER.warning("Training creation rejected. Training date is required");
            throw new IllegalArgumentException("Training date is required");
        }

        if (trainingDuration <= 0) {
            LOGGER.log(Level.WARNING, "Training creation rejected. Invalid duration: {0}", trainingDuration);
            throw new IllegalArgumentException("Training duration must be positive");
        }

        Training training = new Training(UUID.randomUUID(), traineeId, trainerId, trainingName, trainingType, trainingDate, trainingDuration);
        Training created = trainingDao.create(training);
        LOGGER.log(Level.INFO, "Training created successfully. ID: {0}", training.getID());
        return created;
    }

    public Training findById(UUID trainingId) {
        return trainingDao.findById(trainingId).orElseThrow(() -> {
            LOGGER.log(Level.WARNING, "Training not found. ID: {0}", trainingId);
            return new NoSuchElementException("Training not found");
        });
    }

    public List<Training> findAll() {
        return trainingDao.findAll();
    }

}
