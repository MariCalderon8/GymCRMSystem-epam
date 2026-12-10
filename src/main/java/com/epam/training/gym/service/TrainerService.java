package com.epam.training.gym.service;

import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.TrainingType;
import com.epam.training.gym.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class TrainerService{

    private TrainerDao trainerDao;
    private UserService userService;
    private TrainingTypeService trainingTypeService;

    private static final Logger LOGGER = Logger.getLogger(TrainerService.class.getName());

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    @Autowired
    public void setTrainingTypeService(TrainingTypeService trainingTypeService){
        this.trainingTypeService = trainingTypeService;
    }

    @Transactional
    public Trainer create(String firstName, String lastName, UUID specializationId) {
        TrainingType specialization = trainingTypeService.findById(specializationId);
        String username = userService.generateUsername(firstName, lastName);
        String password = userService.generatePassword();
        User user = new User(firstName, lastName, username, password);

        Trainer trainer = new Trainer(user, specialization);
        Trainer created = trainerDao.create(trainer);

        LOGGER.log(Level.INFO, "Trainer created successfully. ID: {0}", created.getId());
        return created;
    }

    @Transactional(readOnly = true)
    public Trainer findById(UUID trainerId) {
        return trainerDao.findById(trainerId).orElseThrow(() -> {
            LOGGER.log(Level.WARNING, "Trainer not found. ID: {0}", trainerId);
            return new NoSuchElementException("Trainer not found");
        });
    }

    @Transactional(readOnly = true)
    public Trainer findByUsername(String username) {
        return trainerDao.findByUsername(username).orElseThrow(() -> {
            LOGGER.warning("Trainer not found by username");
            return new NoSuchElementException("Trainer not found");
        });
    }

    @Transactional(readOnly = true)
    public List<Trainer> findAll() {
        return trainerDao.findAll();
    }

    @Transactional
    public Trainer update(UUID trainerId, String firstName, String lastName, boolean active, UUID specializationId) {
        Trainer trainer = trainerDao.findById(trainerId)
                .orElseThrow(() -> {
                    LOGGER.warning("Trainer not found for update");
                    return new NoSuchElementException("Trainer not found");
                });

        TrainingType specialization = trainingTypeService.findById(specializationId);

        trainer.setSpecialization(specialization);
        userService.validateNames(firstName, lastName);

        User user = trainer.getUser();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setActive(active);

        trainer.setSpecialization(specialization);

        LOGGER.log(Level.INFO, "Trainer updated successfully. ID: {0}", trainer.getId());
        return trainer;
    }
}
