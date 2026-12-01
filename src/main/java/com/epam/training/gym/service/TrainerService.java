package com.epam.training.gym.service;

import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.TrainingType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Service
public class TrainerService{

    private TrainerDao trainerDao;
    private UserService userService;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public Trainer create(String firstName, String lastName, TrainingType specialization) {
        Objects.requireNonNull(specialization, "Specialization is required");
        String username = userService.generateUsername(firstName, lastName);
        String password = userService.generatePassword();
        Trainer trainer = new Trainer(UUID.randomUUID(), firstName, lastName, username, password, true, specialization, UUID.randomUUID());
        return trainerDao.create(trainer);
    }

    public Trainer findById(UUID trainerId) {
        return trainerDao.findById(trainerId).orElseThrow(() -> new NoSuchElementException("Trainer not found"));
    }

    public Trainer findByUsername(String username) {
        return trainerDao.findByUsername(username).orElseThrow(() -> new NoSuchElementException("Trainer not found"));
    }

    public List<Trainer> findAll() {
        return trainerDao.findAll();
    }

    public Trainer update(UUID trainerId, String firstName, String lastName, boolean active) {
        Trainer existing = findById(trainerId);
        userService.validateNames(firstName, lastName);
        Trainer updated = new Trainer(existing.getUserId(), firstName, lastName, existing.getUsername(), existing.getPassword(), active, existing.getSpecialization(), existing.getTrainerId());
        return trainerDao.update(updated);
    }
}
