package com.epam.training.gym.dao;

import com.epam.training.gym.model.Training;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrainingDao {

    Training create(Training training);

    Optional<Training> findById(UUID id);

    List<Training> findAll();

    List<Training> findTraineeTrainings(String username, LocalDate fromDate, LocalDate toDate, String trainerName, String trainingType);

    List<Training> findTrainerTrainings(String username, LocalDate fromDate, LocalDate toDate, String traineeName);
}
