package com.epam.training.gym.service;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.model.Trainee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class TraineeService{

    private TraineeDao traineeDao;
    private UserService userService;

    private static final Logger LOGGER = Logger.getLogger(TraineeService.class.getName());

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        String username = userService.generateUsername(firstName, lastName);
        String password = userService.generatePassword();
        Trainee trainee = new Trainee(UUID.randomUUID(), firstName, lastName, username, password, true, dateOfBirth, address);
        Trainee created = traineeDao.create(trainee);
        LOGGER.log(Level.INFO, "Trainee created successfully. ID: {0}", trainee.getUserId());
        return created;
    }

    public Trainee findById(UUID traineeId) {
        return traineeDao.findById(traineeId).orElseThrow(() -> {
            LOGGER.log(Level.WARNING, "Trainee not found. ID: {0}", traineeId);
            return new NoSuchElementException("Trainee not found");
        });
    }

    public Trainee findByUsername(String username) {
        return traineeDao.findByUsername(username).orElseThrow(() -> {
            LOGGER.warning("Trainee not found by username");
            return new NoSuchElementException("Trainee not found");
        });
    }

    public List<Trainee> findAll() {
        return traineeDao.findAll();
    }

    public Trainee update(UUID traineeId, String firstName, String lastName, LocalDate dateOfBirth, String address, boolean active) {
        Trainee existing = findById(traineeId);
        userService.validateNames(firstName, lastName);
        Trainee updated = new Trainee(existing.getUserId(), firstName, lastName, existing.getUsername(), existing.getPassword(), active, dateOfBirth, address);
        Trainee result = traineeDao.update(updated);
        LOGGER.log(Level.INFO, "Trainee updated successfully. ID: {0}", result.getUserId());
        return result;    }

    public void delete(UUID traineeId) {
        if (!traineeDao.deleteById(traineeId)) {
            LOGGER.log(Level.WARNING, "Cannot delete trainee. ID {0} not found", traineeId);
            throw new NoSuchElementException("Trainee not found");
        }
        LOGGER.info("Trainee deleted successfully.");
    }

}
