package com.epam.training.gym.service;

import com.epam.training.gym.dao.TrainingTypeDao;
import com.epam.training.gym.model.TrainingType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.logging.Logger;

@Service
public class TrainingTypeService {

    private static final Logger LOGGER = Logger.getLogger(TrainingTypeService.class.getName());

    private TrainingTypeDao trainingTypeDao;

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    @Transactional(readOnly = true)
    public TrainingType findById(UUID id) {
        return trainingTypeDao.findById(id).orElseThrow(() -> {
            LOGGER.warning("Training type not found by ID");
            return new NoSuchElementException("Training type not found");
        });
    }

    @Transactional(readOnly = true)
    public TrainingType findByName(String name) {
        return trainingTypeDao.findByName(name).orElseThrow(() -> {
            LOGGER.warning("Training type not found by name");
            return new NoSuchElementException("Training type not found");
        });
    }

    @Transactional(readOnly = true)
    public List<TrainingType> findAll() {
        return trainingTypeDao.findAll();
    }
}
