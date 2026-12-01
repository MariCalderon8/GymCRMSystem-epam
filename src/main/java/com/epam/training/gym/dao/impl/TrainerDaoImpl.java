package com.epam.training.gym.dao.impl;

import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.model.Trainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TrainerDaoImpl implements TrainerDao {

    private Map<UUID, Trainer> storage;

    @Autowired
    public void setStorage(@Qualifier("trainerMap") Map<UUID, Trainer> storage) {
        this.storage = storage;
    }

    @Override
    public Trainer create(Trainer trainer) {
        UUID id = trainer.getTrainerId();

        if (storage.putIfAbsent(id, trainer) != null) {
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
        UUID id = trainer.getTrainerId();

        if (storage.replace(id, trainer) == null) {
            throw new NoSuchElementException("Trainer not found");
        }

        return trainer;
    }


}
