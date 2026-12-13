package com.epam.training.gym.service;

import com.epam.training.gym.dao.UserDao;
import com.epam.training.gym.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.NoSuchElementException;

@Service
public class UserService {

    private UserDao userDao;

    private static final int PASSWORD_LENGTH = 10;
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private final SecureRandom random = new SecureRandom();
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class.getName());

    public UserService(UserDao userDao) {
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
            LOGGER.warn("User validation failed. First name is required");
            throw new IllegalArgumentException("First name is required");
        }

        if (lastName == null || lastName.isBlank()) {
            LOGGER.warn("User validation failed. Last name is required");
            throw new IllegalArgumentException("Last name is required");
        }
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword){
        if (newPassword == null || newPassword.isBlank()) {
            LOGGER.warn("New password is required");
            throw new IllegalArgumentException("New password is required");
        }

        User user = userDao.findByUsername(username).orElseThrow(() -> new NoSuchElementException("User not found"));
        if (oldPassword == null || !oldPassword.equals(user.getPassword())) {
            LOGGER.warn("Password change rejected");
            throw new IllegalArgumentException("Incorrect current password");
        }

        if (newPassword.equals(oldPassword)) {
            LOGGER.warn("Password change rejected");
            throw new IllegalArgumentException("New password must be different");
        }

        if (newPassword.length() < PASSWORD_LENGTH) {
            LOGGER.warn("Password change rejected");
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
            LOGGER.warn("User status change rejected");
            throw new IllegalStateException(active ? "User is already active" : "User is already inactive");
        }

        user.setActive(active);
        LOGGER.info("User status changed successfully");
    }
}
