package com.epam.training.gym.dao.impl;

import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.model.Trainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class TrainerDaoImpl implements TrainerDao {

    private Map<UUID, Trainer> storage;

    private static final Logger LOGGER = Logger.getLogger(TrainerDaoImpl.class.getName());

    @Autowired
    public void setStorage(@Qualifier("trainerMap") Map<UUID, Trainer> storage) {
        this.storage = storage;
    }

    @Override
    public Trainer create(Trainer trainer) {
        UUID id = trainer.getUserId();

        if (storage.putIfAbsent(id, trainer) != null) {
            LOGGER.log(Level.WARNING, "Cannot store trainer. Duplicate ID: {0}", trainer.getUserId());
            throw new IllegalArgumentException("Trainer already exists");
        }

        return trainer;
    }

    @Override
    public Optional<Trainer> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        return storage.values()
                .stream()
                .filter(trainer ->
                        Objects.equals(
                                trainer.getUsername(),
                                username
                        ))
                .findFirst();
    }

    @Override
    public List<Trainer> findAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public Trainer update(Trainer trainer) {
        UUID id = trainer.getUserId();

        if (storage.replace(id, trainer) == null) {
            LOGGER.log(Level.WARNING, "Cannot update trainer. ID not found: {0}", trainer.getUserId());
            throw new NoSuchElementException("Trainer not found");
        }

        return trainer;
    }


}
