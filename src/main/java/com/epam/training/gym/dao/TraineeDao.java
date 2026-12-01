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

    Trainee update(Trainee trainee);

    boolean deleteById(UUID id);

}
