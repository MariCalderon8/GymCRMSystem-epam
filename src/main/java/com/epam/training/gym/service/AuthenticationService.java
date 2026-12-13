package com.epam.training.gym.service;

import com.epam.training.gym.dao.UserDao;
import com.epam.training.gym.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.logging.Logger;

@Service
public class AuthenticationService {

    private UserDao userDao;
    private String loggedInUsername;

    private static final Logger LOGGER = Logger.getLogger(AuthenticationService.class.getName());

    @Autowired
    public void setUserDao(UserDao userDao) {
        this.userDao = userDao;
    }

    @Transactional(readOnly = true)
    public boolean login(String username, String password) {
        loggedInUsername = null;

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            LOGGER.warning("Authentication failed");
            return false;
        }

        boolean authenticated = userDao.findByUsername(username)
                .filter(user -> password.equals(user.getPassword()))
                .filter(User::isActive)
                .isPresent();

        if (authenticated) {
            loggedInUsername = username;
            LOGGER.info("Authentication successful");
        } else {
            LOGGER.warning("Authentication failed");
        }

        return authenticated;
    }

    public void logout() {
        loggedInUsername = null;
        LOGGER.info("Session closed");
    }

    public boolean isAuthenticated() {
        return loggedInUsername != null;
    }

    public String getLoggedInUsername() {
        return loggedInUsername;
    }

    public void requireAuthentication() {
        if (!isAuthenticated()) {
            LOGGER.warning("Authentication required");
            throw new SecurityException("Authentication required");
        }
    }

}
