package com.epam.training.gym.service;

import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.TrainingType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class TrainerService{

    private TrainerDao trainerDao;
    private UserService userService;

    private static final Logger LOGGER = Logger.getLogger(TrainerService.class.getName());

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public Trainer create(String firstName, String lastName, TrainingType specialization) {
        if (specialization == null) {
            LOGGER.warning("Trainer creation rejected. Specialization is required");
            throw new NullPointerException("Specialization is required");
        }

        String username = userService.generateUsername(firstName, lastName);
        String password = userService.generatePassword();
        Trainer trainer = new Trainer(UUID.randomUUID(), firstName, lastName, username, password, true, specialization);
        Trainer created = trainerDao.create(trainer);
        LOGGER.log(Level.INFO, "Trainer created successfully. ID: {0}", created.getUserId());
        return created;
    }

    public Trainer findById(UUID trainerId) {
        return trainerDao.findById(trainerId).orElseThrow(() -> {
            LOGGER.log(Level.WARNING, "Trainer not found. ID: {0}", trainerId);
            return new NoSuchElementException("Trainer not found");
        });
    }

    public Trainer findByUsername(String username) {
        return trainerDao.findByUsername(username).orElseThrow(() -> {
            LOGGER.warning("Trainer not found by username");
            return new NoSuchElementException("Trainer not found");
        });
    }

    public List<Trainer> findAll() {
        return trainerDao.findAll();
    }

    public Trainer update(UUID trainerId, String firstName, String lastName, boolean active) {
        Trainer existing = findById(trainerId);
        userService.validateNames(firstName, lastName);
        Trainer updated = new Trainer(existing.getUserId(), firstName, lastName, existing.getUsername(), existing.getPassword(), active, existing.getSpecialization());
        Trainer result = trainerDao.update(updated);
        LOGGER.log(Level.INFO, "Trainer updated successfully. ID: {0}", result.getUserId());
        return result;
    }
}
