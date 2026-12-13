package com.epam.training.gym.service;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.dao.UserDao;
import com.epam.training.gym.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.NoSuchElementException;
import java.util.logging.Logger;

@Service
public class UserService {

    private UserDao userDao;
    private static final int PASSWORD_LENGTH = 10;
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private final SecureRandom random = new SecureRandom();
    private static final Logger LOGGER = Logger.getLogger(UserService.class.getName());

    @Autowired
    public void setUserDao(UserDao userDao){
        this.userDao = userDao;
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
        return userDao.findByUsername(username).isPresent();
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

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword){
        if (newPassword == null || newPassword.isBlank()) {
            LOGGER.warning("New password is required");
            throw new IllegalArgumentException("New password is required");
        }

        User user = userDao.findByUsername(username).orElseThrow(() -> new NoSuchElementException("User not found"));
        if (oldPassword == null || !oldPassword.equals(user.getPassword())) {
            LOGGER.warning("Password change rejected");
            throw new IllegalArgumentException("Incorrect current password");
        }

        if (newPassword.equals(oldPassword)) {
            LOGGER.warning("Password change rejected");
            throw new IllegalArgumentException("New password must be different");
        }

        if (newPassword.length() < PASSWORD_LENGTH) {
            LOGGER.warning("Password change rejected");
            throw new IllegalArgumentException(
                    "Password should be at least " + PASSWORD_LENGTH + " characters");
        }
        user.setPassword(newPassword);
        LOGGER.info("Password changed successfully");
    }

    @Transactional
    public void changeActiveStatus(String username, boolean active) {
        User user = userDao.findByUsername(username).orElseThrow(() -> new NoSuchElementException("User not found"));

        if (user.isActive() == active) {
            LOGGER.warning("User status change rejected");
            throw new IllegalStateException(active ? "User is already active" : "User is already inactive");
        }

        user.setActive(active);
        LOGGER.info("User status changed successfully");
    }
}
