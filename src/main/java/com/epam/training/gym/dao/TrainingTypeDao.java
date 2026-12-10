package com.epam.training.gym.dao;

import com.epam.training.gym.model.TrainingType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrainingTypeDao {
    Optional<TrainingType> findById(UUID id);

    Optional<TrainingType> findByName(String name);

    List<TrainingType> findAll();
}
