package com.epam.training.gym.dao.impl;

import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.model.Trainer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class TrainerDaoImpl implements TrainerDao {

    private EntityManager entityManager;

    @PersistenceContext
    public void setEntityManager(EntityManager entityManager){
        this.entityManager = entityManager;
    }

    @Override
    public Trainer create(Trainer trainer) {
        entityManager.persist(trainer);
        return trainer;
    }

    @Override
    public Optional<Trainer> findById(UUID id) {
        return entityManager.createQuery("SELECT t FROM Trainer t JOIN FETCH t.user JOIN FETCH t.specialization WHERE t.id = :id", Trainer.class)
                .setParameter("id", id)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        return entityManager.createQuery("SELECT t FROM Trainer t JOIN FETCH t.user JOIN FETCH t.specialization WHERE t.user.username = :username", Trainer.class)
                .setParameter("username", username)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public List<Trainer> findAll() {
        return entityManager.createQuery("SELECT t FROM Trainer t JOIN FETCH t.user JOIN FETCH t.specialization", Trainer.class)
                .getResultList();
    }

    @Override
    public List<Trainer> findUnassignedByTraineeId(UUID traineeId) {
        return entityManager.createQuery("""
                        SELECT trainer FROM Trainer trainer
                        JOIN FETCH trainer.user trainerUser
                        JOIN FETCH trainer.specialization
                        WHERE trainerUser.active = true
                        AND NOT EXISTS (
                            SELECT assignment FROM TraineeTrainer assignment
                            WHERE assignment.trainee.id = :traineeId
                            AND assignment.trainer = trainer
                        )
                        """, Trainer.class)
                .setParameter("traineeId", traineeId)
                .getResultList();
    }
}
