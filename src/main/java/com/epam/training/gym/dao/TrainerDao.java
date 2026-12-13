package com.epam.training.gym.dao;

import com.epam.training.gym.model.Trainer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrainerDao {

    Trainer create(Trainer trainer);

    Optional<Trainer> findById(UUID id);

    Optional<Trainer> findByUsername(String username);

    List<Trainer> findAll();

    List<Trainer> findUnassignedByTraineeId(UUID traineeId);
}
