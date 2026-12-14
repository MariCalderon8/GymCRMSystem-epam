package com.epam.training.gym.dao.impl;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.model.Trainee;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TraineeDaoImpl extends BaseDao<Trainee> implements TraineeDao {

    private static final String SELECT_QUERY = "SELECT t FROM Trainee t JOIN FETCH t.user";

    private static final Logger LOGGER = LoggerFactory.getLogger(TraineeDaoImpl.class);

    public TraineeDaoImpl(EntityManager entityManager) {
        super(entityManager, Trainee.class, SELECT_QUERY);
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        return findOne("t.user.username = :username", "username", username);
    }

    @Override
    public Optional<Trainee> findProfileByUsername(String username) {
        return entityManager.createQuery("""
                    SELECT DISTINCT t FROM Trainee t
                    JOIN FETCH t.user
                    LEFT JOIN FETCH t.assignments assignment
                    LEFT JOIN FETCH assignment.trainer trainer
                    LEFT JOIN FETCH trainer.user
                    LEFT JOIN FETCH trainer.specialization
                    WHERE t.user.username = :username
                    """, Trainee.class)
                .setParameter("username", username)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public boolean deleteByUsername(String username) {
        LOGGER.debug("Deleting trainee by username");
        Optional<Trainee> trainee = findByUsername(username);

        if (trainee.isEmpty()) {
            return false;
        }

        entityManager.remove(trainee.get());
        return true;
    }

    @Override
    public List<Trainee> findAssignedByTrainerId(UUID trainerId) {

        LOGGER.debug("Finding assigned trainees for trainer ID: {}", trainerId);

        return entityManager.createQuery("""
            SELECT t FROM Trainee t
            JOIN FETCH t.user
            WHERE EXISTS (
                SELECT assignment FROM TraineeTrainer assignment
                WHERE assignment.trainer.id = :trainerId
                AND assignment.trainee = t
            )
            """, Trainee.class)
                .setParameter("trainerId", trainerId)
                .getResultList();
    }
}
