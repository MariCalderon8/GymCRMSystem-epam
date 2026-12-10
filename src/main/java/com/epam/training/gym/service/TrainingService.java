package com.epam.training.gym.service;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.dao.TrainingDao;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.Training;
import com.epam.training.gym.model.TrainingType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class TrainingService {

    private TrainingDao trainingDao;
    private TraineeService traineeService;
    private TrainerService trainerService;
    private TrainingTypeService trainingTypeService;

    private static final Logger LOGGER = Logger.getLogger(TrainingService.class.getName());

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao) {
        this.trainingDao = trainingDao;
    }

    @Autowired
    public void setTraineeService(TraineeService traineeService) {
        this.traineeService = traineeService;
    }

    @Autowired
    public void setTrainerService(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    @Autowired
    public void setTrainingTypeService(TrainingTypeService trainingTypeService) {
        this.trainingTypeService = trainingTypeService;
    }

    @Transactional
    public Training create(UUID traineeId, UUID trainerId, String name, UUID trainingTypeId, LocalDateTime date, int duration) {

        if (name == null || name.isBlank()) {
            LOGGER.warning("Training name is required");
            throw new IllegalArgumentException("Training name is required");
        }

        if (date == null) {
            LOGGER.warning("Training date is required");
            throw new IllegalArgumentException("Training date is required");
        }

        if (duration <= 0) {
            LOGGER.warning("Training duration must be positive");
            throw new IllegalArgumentException("Training duration must be positive");
        }

        if (trainingTypeId == null) {
            LOGGER.warning("Training type is required");
            throw new IllegalArgumentException("Training type is required");
        }

        Trainee trainee = traineeService.findById(traineeId);
        Trainer trainer = trainerService.findById(trainerId);
        TrainingType trainingType = trainingTypeService.findById(trainingTypeId);

        Training training = new Training(trainee, trainer, name, trainingType, date, duration);

        Training created = trainingDao.create(training);

        LOGGER.log(Level.INFO, "Training registered for persistence. ID: {0}", created.getId());

        return created;
    }

    @Transactional(readOnly = true)
    public Training findById(UUID id) {
        return trainingDao.findById(id).orElseThrow(() -> {
            LOGGER.warning("Training not found");
            return new NoSuchElementException("Training not found");
        });
    }

    @Transactional(readOnly = true)
    public List<Training> findAll() {
        return trainingDao.findAll();
    }

}
