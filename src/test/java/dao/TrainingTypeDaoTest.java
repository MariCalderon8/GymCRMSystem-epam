package dao;

import com.epam.training.gym.dao.TrainingTypeDao;
import com.epam.training.gym.dao.impl.*;
import static org.junit.jupiter.api.Assertions.*;

import com.epam.training.gym.model.TrainingType;
import config.PersistenceTestTC;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.UUID;

public class TrainingTypeDaoTest extends PersistenceTestTC {

    private TrainingTypeDao trainingTypeDao;
    private UUID fitnessId;
    private UUID yogaId;

    @BeforeEach
    void setUp() {
        trainingTypeDao = context.getBean(TrainingTypeDao.class);
        fitnessId = UUID.randomUUID();
        yogaId = UUID.randomUUID();
        insertTrainingType(fitnessId, "Fitness");
        insertTrainingType(yogaId, "Yoga");
    }

    private void insertTrainingType(UUID id, String name) {
        entityManager.createNativeQuery("""
                INSERT INTO training_types (id, name)
                VALUES (:id, :name)
                """)
                .setParameter("id", id)
                .setParameter("name", name)
                .executeUpdate();
    }

    @Test
    void shouldFindTrainingTypeById() {
        TrainingType result = trainingTypeDao.findById(fitnessId).orElseThrow();
        assertEquals("Fitness", result.getName());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        assertTrue(trainingTypeDao.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void shouldFindTrainingTypeByName() {
        TrainingType result = trainingTypeDao.findByName("Fitness").orElseThrow();
        assertEquals(fitnessId, result.getId());
    }

    @Test
    void shouldReturnEmptyWhenNameDoesNotExist() {
        assertTrue(trainingTypeDao.findByName("Unknown").isEmpty());
    }

    @Test
    void shouldFindAllTrainingTypes() {
        List<TrainingType> result = trainingTypeDao.findAll();
        assertEquals(2, result.size());
    }
}

