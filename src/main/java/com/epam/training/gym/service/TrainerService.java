package com.epam.training.gym.service;

import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.TrainingType;
import com.epam.training.gym.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class TrainerService{

    private final TrainerDao trainerDao;
    private final UserService userService;
    private final TrainingTypeService trainingTypeService;

    private static final Logger LOGGER = LoggerFactory.getLogger(TrainerService.class.getName());

    public TrainerService(TrainerDao trainerDao, UserService userService, TrainingTypeService trainingTypeService) {
        this.trainerDao = trainerDao;
        this.userService = userService;
        this.trainingTypeService = trainingTypeService;
    }

    @Transactional
    public Trainer create(String firstName, String lastName, UUID specializationId) {
        validateSpecialization(specializationId);
        TrainingType specialization = trainingTypeService.findById(specializationId);
        String username = userService.generateUsername(firstName, lastName);
        String password = userService.generatePassword();
        User user = new User(firstName, lastName, username, password);

        Trainer trainer = new Trainer(user, specialization);
        Trainer created = trainerDao.create(trainer);

        LOGGER.info("Trainer created successfully. ID: {}", created.getId());
        return created;
    }

    @Transactional(readOnly = true)
    public Trainer findById(UUID trainerId) {
        return trainerDao.findById(trainerId).orElseThrow(() -> {
            LOGGER.warn("Trainer not found. ID: {}", trainerId);
            return new NoSuchElementException("Trainer not found");
        });
    }

    @Transactional(readOnly = true)
    public Trainer findByUsername(String username) {
        return trainerDao.findByUsername(username).orElseThrow(() -> {
            LOGGER.warn("Trainer not found by username");
            return new NoSuchElementException("Trainer not found");
        });
    }

    @Transactional(readOnly = true)
    public List<Trainer> findAll() {
        return trainerDao.findAll();
    }

    @Transactional
    public Trainer update(UUID trainerId, String firstName, String lastName, boolean active, UUID specializationId) {
        validateSpecialization(specializationId);
        Trainer trainer = trainerDao.findById(trainerId)
                .orElseThrow(() -> {
                    LOGGER.warn("Trainer not found for update");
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

        LOGGER.info("Trainer updated successfully. ID: {}", trainer.getId());
        return trainer;
    }

    private void validateSpecialization(UUID specializationId) {
        if (specializationId == null) {
            LOGGER.warn("Specialization is required");
            throw new IllegalArgumentException("Specialization is required");
        }
    }
}
