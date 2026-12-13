package com.epam.training.gym.dao.impl;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.model.Trainee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class TraineeDaoImpl extends BaseDao<Trainee> implements TraineeDao {

    private static final String SELECT_QUERY = "SELECT t FROM Trainee t JOIN FETCH t.user";

    public TraineeDaoImpl(EntityManager entityManager) {
        super(entityManager, Trainee.class, SELECT_QUERY);
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        return findOne("t.user.username = :username", "username", username);
    }

    @Override
    public boolean deleteByUsername(String username) {
        Optional<Trainee> trainee = findByUsername(username);

        if (trainee.isEmpty()) {
            return false;
        }

        entityManager.remove(trainee.get());
        return true;
    }
}
