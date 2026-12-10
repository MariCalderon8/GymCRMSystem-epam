package com.epam.training.gym.dao;

import com.epam.training.gym.model.User;

import java.util.Optional;

public interface UserDao {
    Optional<User> findByUsername(String username);
}
