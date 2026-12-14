package com.epam.training.gym.dao;

import com.epam.training.gym.model.Trainee;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TraineeDao {

    Trainee create(Trainee trainee);

    Optional<Trainee> findById(UUID id);

    Optional<Trainee> findByUsername(String username);

    List<Trainee> findAll();

    boolean deleteByUsername(String username);

    Optional<Trainee> findProfileByUsername(String username);

    List<Trainee> findAssignedByTrainerId(UUID trainerId);

}
