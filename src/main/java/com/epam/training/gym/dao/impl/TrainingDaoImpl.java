package com.epam.training.gym.dao.impl;

import com.epam.training.gym.dao.TrainingDao;
import com.epam.training.gym.model.Training;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class TrainingDaoImpl implements TrainingDao {

    private EntityManager entityManager;

    @PersistenceContext
    public void setEntityManager(EntityManager entityManager){
        this.entityManager = entityManager;
    }

    @Override
    public Training create(Training training) {
        entityManager.persist(training);
        return training;
    }

    @Override
    public Optional<Training> findById(UUID id) {
        return entityManager.createQuery("""
                SELECT t FROM Training t
                JOIN FETCH t.trainee tr
                JOIN FETCH tr.user
                JOIN FETCH t.trainer tn
                JOIN FETCH tn.user
                JOIN FETCH t.trainingType
                WHERE t.id = :id
                """, Training.class).setParameter("id", id).getResultList().stream().findFirst();
    }

    @Override
    public List<Training> findAll() {
        return entityManager.createQuery("""
                SELECT t FROM Training t
                JOIN FETCH t.trainee tr
                JOIN FETCH tr.user
                JOIN FETCH t.trainer tn
                JOIN FETCH tn.user
                JOIN FETCH t.trainingType
                """, Training.class).getResultList();
    }
}
