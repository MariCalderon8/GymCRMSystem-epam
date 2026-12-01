package com.epam.training.gym.dao.impl;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.model.Trainee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TraineeDaoImpl implements TraineeDao {

    private Map<UUID, Trainee> storage;

    @Autowired
    public void setStorage(@Qualifier("traineeMap") Map<UUID, Trainee> storage) {
        this.storage = storage;
    }

    @Override
    public Trainee create(Trainee trainee) {
        UUID id = trainee.getTraineeId();

        if (storage.putIfAbsent(id, trainee) != null) {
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
        UUID id = trainee.getTraineeId();

        if (storage.replace(id, trainee) == null) {
            throw new NoSuchElementException("Trainee not found");
        }

        return trainee;
    }

    @Override
    public boolean deleteById(UUID id) {
        return storage.remove(id) != null;
    }
}
