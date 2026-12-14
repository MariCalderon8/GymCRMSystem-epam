package com.epam.training.gym.service;

import com.epam.training.gym.dao.UserDao;
import com.epam.training.gym.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

@Service
@RequestScope
public class AuthenticationService {

    private final UserDao userDao;
    private String loggedInUsername;

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationService.class.getName());

    public AuthenticationService(UserDao userDao) {
        this.userDao = userDao;
    }

    @Transactional(readOnly = true)
    public boolean login(String username, String password) {
        loggedInUsername = null;

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            LOGGER.warn("Authentication failed");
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
            LOGGER.warn("Authentication failed");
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
            LOGGER.warn("Authentication required");
            throw new SecurityException("Authentication required");
        }
    }

}
