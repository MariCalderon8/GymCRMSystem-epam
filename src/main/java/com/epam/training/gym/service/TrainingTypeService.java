package com.epam.training.gym.service;

import com.epam.training.gym.dao.TrainingTypeDao;
import com.epam.training.gym.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class TrainingTypeService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TrainingTypeService.class.getName());

    private final TrainingTypeDao trainingTypeDao;

    public TrainingTypeService(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    @Transactional(readOnly = true)
    public TrainingType findById(UUID id) {
        return trainingTypeDao.findById(id).orElseThrow(() -> {
            LOGGER.warn("Training type not found by ID");
            return new NoSuchElementException("Training type not found");
        });
    }

    @Transactional(readOnly = true)
    public TrainingType findByName(String name) {
        return trainingTypeDao.findByName(name).orElseThrow(() -> {
            LOGGER.warn("Training type not found by name");
            return new NoSuchElementException("Training type not found");
        });
    }

    @Transactional(readOnly = true)
    public List<TrainingType> findAll() {
        return trainingTypeDao.findAll();
    }
}
