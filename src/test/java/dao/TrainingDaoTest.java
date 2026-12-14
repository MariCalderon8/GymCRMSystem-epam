package dao;

import com.epam.training.gym.dao.impl.TrainingDaoImpl;
import com.epam.training.gym.model.Training;
import com.epam.training.gym.model.TrainingType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class TrainingDaoTest {

    private TrainingDaoImpl trainingDao;
    private Map<UUID, Training> storage;
    private Training training;
    private TrainingType trainingType;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();
        trainingDao = new TrainingDaoImpl();
        trainingDao.setStorage(storage);
        trainingType = new TrainingType(UUID.randomUUID(), "Fitness");
        training = new Training(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Morning fitness",
                trainingType,
                LocalDateTime.of(2026, 12, 2, 8, 0),
                60
        );
    }

    @Test
    void shouldCreateTraining() {
        trainingDao.create(training);

        assertEquals(1, storage.size());
        assertSame(training, storage.get(training.getID()));
    }

    @Test
    void shouldRejectDuplicateId() {
        trainingDao.create(training);
        Training duplicate = new Training(
                training.getID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Another training",
                trainingType,
                LocalDateTime.of(2026, 12, 3, 8, 0),
                30
        );

        assertThrows(IllegalArgumentException.class, () -> trainingDao.create(duplicate));
        assertEquals(1, storage.size());
        assertSame(training, storage.get(training.getID()));
    }

    @Test
    void shouldFindTrainingById() {
        storage.put(training.getID(), training);
        assertSame(training, trainingDao.findById(training.getID()).orElseThrow());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        assertTrue(trainingDao.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void shouldFindAllTrainings() {
        Training secondTraining = new Training(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Afternoon fitness",
                trainingType,
                LocalDateTime.of(2026, 12, 3, 14, 0),
                45
        );
        storage.put(training.getID(), training);
        storage.put(secondTraining.getID(), secondTraining);
        var result = trainingDao.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(training));
        assertTrue(result.contains(secondTraining));
    }

    @Test
    void shouldReturnEmptyListWhenStorageIsEmpty() {
        assertTrue(trainingDao.findAll().isEmpty());
    }
}
