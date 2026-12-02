package com.epam.training.gym.service;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.dao.TrainerDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.logging.Logger;

@Service
public class UserService {

    private TraineeDao traineeDao;
    private TrainerDao trainerDao;

    private static final int PASSWORD_LENGTH = 10;
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private final SecureRandom random = new SecureRandom();
    private static final Logger LOGGER = Logger.getLogger(UserService.class.getName());

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    public String generateUsername(String firstName, String lastName) {

        validateNames(firstName, lastName);
        String baseUsername = firstName + "." + lastName;
        String username = baseUsername;
        int suffix = 1;

        while (usernameExists(username)) {
            username = baseUsername + suffix++;
        }
        LOGGER.info("Username generated successfully");
        return username;
    }

    public String generatePassword() {

        StringBuilder password = new StringBuilder();
        for (int i = 0; i < PASSWORD_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            password.append(CHARACTERS.charAt(index));
        }

        return password.toString();
    }

    private boolean usernameExists(String username) {
        return traineeDao.findByUsername(username).isPresent() || trainerDao.findByUsername(username).isPresent();
    }

    public void validateNames(String firstName, String lastName) {

        if (firstName == null || firstName.isBlank()) {
            LOGGER.warning("User validation failed. First name is required");
            throw new IllegalArgumentException("First name is required");
        }

        if (lastName == null || lastName.isBlank()) {
            LOGGER.warning("User validation failed. Last name is required");
            throw new IllegalArgumentException("Last name is required");
        }
    }
}
