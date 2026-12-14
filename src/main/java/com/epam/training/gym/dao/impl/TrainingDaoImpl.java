package com.epam.training.gym.dao.impl;

import com.epam.training.gym.dao.TrainingDao;
import com.epam.training.gym.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class TrainingDaoImpl implements TrainingDao {

    private Map<UUID, Training> storage;

    private static final Logger LOGGER = Logger.getLogger(TrainingDaoImpl.class.getName());

    @Autowired
    public void setStorage(@Qualifier("trainingMap") Map<UUID, Training> storage) {
        this.storage = storage;
    }

    @Override
    public Training create(Training training) {
        UUID id = training.getID();

        if(storage.putIfAbsent(id, training) != null){
            LOGGER.log(Level.WARNING, "Cannot store training. Duplicate ID: {0}", training.getID());
            throw new IllegalArgumentException("Training already exists");
        }
        return training;
    }

    @Override
    public Optional<Training> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Training> findAll() {
        return List.copyOf(storage.values());
    }
}
