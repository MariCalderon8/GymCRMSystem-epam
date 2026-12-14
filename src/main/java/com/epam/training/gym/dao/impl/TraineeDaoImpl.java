package com.epam.training.gym.dao.impl;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.model.Trainee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class TraineeDaoImpl implements TraineeDao {

    private Map<UUID, Trainee> storage;

    private static final Logger LOGGER = Logger.getLogger(TraineeDaoImpl.class.getName());

    @Autowired
    public void setStorage(@Qualifier("traineeMap") Map<UUID, Trainee> storage) {
        this.storage = storage;
    }

    @Override
    public Trainee create(Trainee trainee) {
        UUID id = trainee.getUserId();

        if (storage.putIfAbsent(id, trainee) != null) {
            LOGGER.log(Level.WARNING, "Cannot store trainee. Duplicate ID: {0}", trainee.getUserId());
            throw new IllegalArgumentException("Trainee already exists");
        }

        return trainee;
    }

    @Override
    public Optional<Trainee> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        return storage.values()
                .stream()
                .filter(trainee ->
                        Objects.equals(
                                trainee.getUsername(),
                                username
                        ))
                .findFirst();
    }

    @Override
    public List<Trainee> findAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public Trainee update(Trainee trainee) {
        UUID id = trainee.getUserId();

        if (storage.replace(id, trainee) == null) {
            LOGGER.log(Level.WARNING, "Cannot update trainee. ID not found: {0}", trainee.getUserId());
            throw new NoSuchElementException("Trainee not found");
        }

        return trainee;
    }

    @Override
    public boolean deleteById(UUID id) {
        return storage.remove(id) != null;
    }
}
