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
public class TrainerDaoImpl extends BaseDao<Trainer> implements TrainerDao {

    private static final String SELECT_QUERY = """
            SELECT t FROM Trainer t
            JOIN FETCH t.user
            JOIN FETCH t.specialization
            """;

    public TrainerDaoImpl(EntityManager entityManager) {
        super(entityManager, Trainer.class, SELECT_QUERY);
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        return findOne("t.user.username = :username",
                "username", username);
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
