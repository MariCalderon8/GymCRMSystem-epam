package com.epam.training.gym.dao.impl;

import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public abstract class BaseDao<T> {

    protected final EntityManager entityManager;
    private final Class<T> entityClass;
    private final String selectQuery;

    private static final Logger LOGGER = LoggerFactory.getLogger(BaseDao.class);

    protected BaseDao(EntityManager entityManager, Class<T> entityClass, String selectQuery) {
        this.entityManager = entityManager;
        this.entityClass = entityClass;
        this.selectQuery = selectQuery;
    }

    public T create(T entity) {
        LOGGER.debug("Persisting {} entity", entityClass.getSimpleName());
        entityManager.persist(entity);
        return entity;
    }

    public Optional<T> findById(UUID id) {
        return findOne("t.id = :id", "id", id);
    }

    public List<T> findAll() {
        LOGGER.debug("Finding all {} entities", entityClass.getSimpleName());
        return entityManager.createQuery(selectQuery, entityClass)
                .getResultList();
    }

    protected Optional<T> findOne(String condition, String parameterName, Object parameterValue) {
        return entityManager.createQuery(selectQuery + " WHERE " + condition, entityClass)
                .setParameter(parameterName, parameterValue)
                .getResultList()
                .stream()
                .findFirst();
    }
}
