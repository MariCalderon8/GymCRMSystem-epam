package com.epam.training.gym.dao.impl;

import com.epam.training.gym.dao.TrainingDao;
import com.epam.training.gym.model.Training;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;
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

    @Override
    public List<Training> findTraineeTrainings(String username, LocalDate fromDate, LocalDate toDate, String trainerName, String trainingType) {
        return findByCriteria(username, fromDate, toDate, trainerName, trainingType, true);
    }

    @Override
    public List<Training> findTrainerTrainings(String username, LocalDate fromDate, LocalDate toDate, String traineeName) {
        return findByCriteria(username, fromDate, toDate, traineeName, null, false);
    }

    private List<Training> findByCriteria(String username, LocalDate fromDate, LocalDate toDate, String name, String trainingType, boolean byTrainee) {

        StringBuilder hql = new StringBuilder("""
                SELECT t FROM Training t
                JOIN FETCH t.trainee trainee
                JOIN FETCH trainee.user traineeUser
                JOIN FETCH t.trainer trainer
                JOIN FETCH trainer.user trainerUser
                JOIN FETCH t.trainingType type
                WHERE
                """);

        Map<String, Object> parameters = new HashMap<>();

        hql.append(byTrainee ? " traineeUser.username" : " trainerUser.username");

        hql.append(" = :username");
        parameters.put("username", username);

        if (fromDate != null) {
            hql.append(" AND t.trainingDate >= :fromDate");
            parameters.put("fromDate", fromDate.atStartOfDay());
        }

        if (toDate != null) {
            hql.append(" AND t.trainingDate < :toDate");
            parameters.put("toDate", toDate.plusDays(1).atStartOfDay());
        }

        if (name != null && !name.isBlank()) {
            String userAlias = byTrainee ? "trainerUser" : "traineeUser";
            hql.append(" AND LOWER(CONCAT(").append(userAlias).append(".firstName, ' ', ").append(userAlias).append(".lastName)) LIKE :name");
            parameters.put("name", "%" + name.trim().toLowerCase(Locale.ROOT) + "%");
        }

        if (trainingType != null && !trainingType.isBlank()) {
            hql.append(" AND LOWER(type.name) = :trainingType");
            parameters.put("trainingType", trainingType.trim().toLowerCase(Locale.ROOT));
        }

        hql.append(" ORDER BY t.trainingDate");
        TypedQuery<Training> query = entityManager.createQuery(hql.toString(), Training.class);
        parameters.forEach(query::setParameter);

        return query.getResultList();
    }
}
