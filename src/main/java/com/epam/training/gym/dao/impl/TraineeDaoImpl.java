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
public class TraineeDaoImpl implements TraineeDao {

    private EntityManager entityManager;

    @PersistenceContext
    public void setEntityManager(EntityManager entityManager){
        this.entityManager = entityManager;
    }

    @Override
    public Trainee create(Trainee trainee) {
        entityManager.persist(trainee);
        return trainee;
    }

    @Override
    public Optional<Trainee> findById(UUID id) {
        return entityManager.createQuery("SELECT t FROM Trainee t JOIN FETCH t.user WHERE t.id = :id", Trainee.class)
                .setParameter("id", id)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        return entityManager.createQuery("SELECT t FROM Trainee t JOIN FETCH t.user WHERE t.user.username = :username", Trainee.class)
                .setParameter("username", username)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public List<Trainee> findAll() {
        return entityManager.createQuery("SELECT t FROM Trainee t JOIN FETCH t.user", Trainee.class)
                .getResultList();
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
