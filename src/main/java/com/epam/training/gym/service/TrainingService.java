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

@Service
public class TrainingService {

    private TrainingDao trainingDao;
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;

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
            throw new NoSuchElementException("Trainee not found");
        }

        if (trainerDao.findById(trainerId).isEmpty()) {
            throw new NoSuchElementException("Trainer not found");
        }

        if (trainingName == null || trainingName.isBlank()) {
            throw new IllegalArgumentException("Training name is required");
        }

        Objects.requireNonNull(trainingType, "Training type is required");
        Objects.requireNonNull(trainingDate, "Training date is required");

        if (trainingDuration <= 0) {
            throw new IllegalArgumentException("Training duration must be positive");
        }

        Training training = new Training(UUID.randomUUID(), traineeId, trainerId, trainingName, trainingType, trainingDate, trainingDuration);
        return trainingDao.create(training);
    }

    public Training findById(UUID trainingId) {
        return trainingDao.findById(trainingId).orElseThrow(() -> new NoSuchElementException("Training not found"));
    }

    public List<Training> findAll() {
        return trainingDao.findAll();
    }

}
