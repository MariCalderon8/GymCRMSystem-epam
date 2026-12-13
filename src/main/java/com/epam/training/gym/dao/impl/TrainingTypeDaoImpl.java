package com.epam.training.gym.dao.impl;

import com.epam.training.gym.dao.TrainingTypeDao;
import com.epam.training.gym.model.TrainingType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TrainingTypeDaoImpl implements TrainingTypeDao {

    private final EntityManager entityManager;

    private static final Logger LOGGER = LoggerFactory.getLogger(TrainingTypeDaoImpl.class);

    public TrainingTypeDaoImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Optional<TrainingType> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(TrainingType.class, id));
    }

    @Override
    public Optional<TrainingType> findByName(String name) {
        return entityManager.createQuery("SELECT t FROM TrainingType t WHERE t.name = :name", TrainingType.class)
                .setParameter("name", name)
                .getResultList()
                .stream().
                findFirst();
    }

    @Override
    public List<TrainingType> findAll() {
        LOGGER.debug("Finding all training types");
        return entityManager.createQuery("SELECT t FROM TrainingType t", TrainingType.class)
                .getResultList();
    }
}
