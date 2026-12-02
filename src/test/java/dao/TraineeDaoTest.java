package dao;

import com.epam.training.gym.dao.impl.TraineeDaoImpl;
import com.epam.training.gym.model.Trainee;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class TraineeDaoTest {

    private TraineeDaoImpl traineeDao;
    private Map<UUID, Trainee> storage;
    private Trainee trainee;

    @BeforeEach
    void setUp() {

        storage = new HashMap<>();

        traineeDao = new TraineeDaoImpl();
        traineeDao.setStorage(storage);

        trainee = new Trainee(
                UUID.randomUUID(),
                "Felipe",
                "Gomez",
                "Felipe.Gomez",
                "Abc1234567",
                true,
                LocalDate.of(2000, 5, 15),
                "Armenia"
        );
    }

    @Test
    void shouldCreateTrainee() {
        traineeDao.create(trainee);

        assertEquals(1, storage.size());
        assertSame(trainee, storage.get(trainee.getUserId()));
    }

    @Test
    void shouldRejectDuplicateId() {
        traineeDao.create(trainee);

        Trainee duplicate = new Trainee(
                trainee.getUserId(),
                "Juan",
                "Perez",
                "Juan.Perez",
                "Abc1234567",
                true,
                null,
                null
        );

        assertThrows(IllegalArgumentException.class, () -> traineeDao.create(duplicate));
        assertEquals(1, storage.size());
        assertSame(trainee, storage.get(trainee.getUserId()));
    }

    @Test
    void shouldFindTraineeById() {
        storage.put(trainee.getUserId(), trainee);
        assertSame(trainee, traineeDao.findById(trainee.getUserId()).orElseThrow());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        assertTrue(traineeDao.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void shouldFindTraineeByUsername() {
        storage.put(trainee.getUserId(), trainee);
        assertSame(trainee, traineeDao.findByUsername("Felipe.Gomez").orElseThrow());
    }

    @Test
    void shouldReturnEmptyWhenUsernameDoesNotExist() {
        assertTrue(traineeDao.findByUsername("Unknown.User").isEmpty());
    }

    @Test
    void shouldFindAllTrainees() {

        Trainee secondTrainee = new Trainee(
                UUID.randomUUID(),
                "Maria",
                "Lopez",
                "Maria.Lopez",
                "Abc1234567",
                true,
                null,
                null
        );

        storage.put(trainee.getUserId(), trainee);
        storage.put(secondTrainee.getUserId(), secondTrainee);

        var result = traineeDao.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(trainee));
        assertTrue(result.contains(secondTrainee));
    }

    @Test
    void shouldReturnEmptyListWhenStorageIsEmpty() {

        assertTrue(traineeDao.findAll().isEmpty());
    }

    @Test
    void shouldUpdateTrainee() {

        storage.put(trainee.getUserId(), trainee);

        Trainee updated = new Trainee(
                trainee.getUserId(),
                "Carlos",
                "Gomez",
                trainee.getUsername(),
                trainee.getPassword(),
                false,
                trainee.getDateOfBirth(),
                "Bogota"
        );

        traineeDao.update(updated);

        Trainee result = storage.get(trainee.getUserId());

        assertEquals(1, storage.size());
        assertEquals("Carlos", result.getFirstName());
        assertEquals("Bogota", result.getAddress());
        assertFalse(result.isActive());
        assertEquals(trainee.getUserId(), result.getUserId());
    }

    @Test
    void shouldRejectUpdateWhenIdDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> traineeDao.update(trainee));
        assertTrue(storage.isEmpty());
    }

    @Test
    void shouldDeleteTrainee() {
        storage.put(trainee.getUserId(), trainee);

        assertTrue(traineeDao.deleteById(trainee.getUserId()));
        assertFalse(storage.containsKey(trainee.getUserId()));
        assertTrue(storage.isEmpty());
    }

    @Test
    void shouldReturnFalseWhenDeletingNonexistentTrainee() {
        assertFalse(traineeDao.deleteById(UUID.randomUUID()));
    }
}
