package com.epam.training.gym.config;

import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.Training;
import com.epam.training.gym.model.TrainingType;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Initializes the in-memory storage with predefined data
 * Uses Spring's BeanPostProcessor to populate storage beans
 * before their initialization is completed.
 */
@Component
public class StorageInitializer implements BeanPostProcessor, EnvironmentAware {

    private List<String> lines;

    @Override
    public void setEnvironment(Environment environment) {
        String path = environment.resolveRequiredPlaceholders("${gym.storage.path}");

        try{
            lines = Files.readAllLines(Path.of(path));
        } catch (IOException e){
            throw new IllegalStateException("Could not read storage initialization file", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object postProcessBeforeInitialization(Object bean, String beanName) {

        switch (beanName) {

            case "traineeMap":
                loadTrainees((Map<UUID, Trainee>) bean);
                break;

            case "trainerMap":
                loadTrainers((Map<UUID, Trainer>) bean);
                break;

            case "trainingMap":
                loadTrainings((Map<UUID, Training>) bean);
                break;
        }

        return bean;
    }

    /**
     * Loads trainee records from the initialization file.
     *
     * @param storage the trainee storage map
     */
    private void loadTrainees(Map<UUID, Trainee> storage) {

        for (String line : lines) {

            if (!line.startsWith("TRAINEE|")) {
                continue;
            }

            String[] data = line.split("\\|", -1);
            Trainee trainee = new Trainee(UUID.fromString(data[1]), data[2], data[3], data[4], data[5], Boolean.parseBoolean(data[6]),
                    UUID.fromString(data[7]), data[8].isBlank() ? null : LocalDate.parse(data[8]), data[9].isBlank() ? null : data[9]);
            putEntity(storage, trainee.getTraineeId(), trainee);
        }
    }

    /**
     * Loads trainer records and their corresponding specializations from the initialization file.
     *
     * @param storage the trainer storage map
     */
    private void loadTrainers(Map<UUID, Trainer> storage) {

        for (String line : lines) {

            if (!line.startsWith("TRAINER|")) {
                continue;
            }

            String[] data = line.split("\\|", -1);
            TrainingType specialization = new TrainingType(UUID.fromString(data[8]), data[9]);
            Trainer trainer = new Trainer(UUID.fromString(data[1]), data[2], data[3], data[4], data[5], Boolean.parseBoolean(data[6]),
                    specialization, UUID.fromString(data[7]));
            putEntity(storage, trainer.getTrainerId(), trainer);
        }
    }


    private void loadTrainings(Map<UUID, Training> storage) {

        for (String line : lines) {

            if (!line.startsWith("TRAINING|")) {
                continue;
            }

            String[] data = line.split("\\|", -1);
            TrainingType trainingType = new TrainingType(UUID.fromString(data[5]), data[6]);
            Training training = new Training(UUID.fromString(data[1]), UUID.fromString(data[2]), UUID.fromString(data[3]), data[4],
                    trainingType, LocalDateTime.parse(data[7]), Integer.parseInt(data[8]));
            putEntity(storage, training.getID(), training);
        }
    }

    /**
     * Inserts an entity into its storage without overwriting an existing record with the same identifier.
     *
     * @param storage the target storage map
     * @param id the unique entity identifier
     * @param entity the entity to store
     * @param <T> the entity type
     * @throws IllegalStateException if the identifier already exists
     */
    private <T> void putEntity(Map<UUID, T> storage, UUID id, T entity) {
        if (storage.putIfAbsent(id, entity) != null) {
            throw new IllegalStateException("Duplicate entity ID: " + id);
        }
    }
}
