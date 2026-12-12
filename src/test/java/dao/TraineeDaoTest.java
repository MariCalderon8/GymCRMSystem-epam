//package dao;
//
//import com.epam.training.gym.dao.impl.TraineeDaoImpl;
//import com.epam.training.gym.model.Trainee;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.time.LocalDate;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.UUID;
//import java.util.NoSuchElementException;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class TraineeDaoTest {
//
//    private TraineeDaoImpl traineeDao;
//    private Map<UUID, Trainee> storage;
//    private Trainee trainee;
//
//    @BeforeEach
//    void setUp() {
//
//        storage = new HashMap<>();
//
//        traineeDao = new TraineeDaoImpl();
//        traineeDao.setStorage(storage);
//
//        trainee = new Trainee(
//                UUID.randomUUID(),
//                "Felipe",
//                "Gomez",
//                "Felipe.Gomez",
//                "Abc1234567",
//                true,
//                LocalDate.of(2000, 5, 15),
//                "Armenia"
//        );
//    }
//
//    @Test
//    void shouldCreateTrainee() {
//        traineeDao.create(trainee);
//
//        assertEquals(1, storage.size());
//        assertSame(trainee, storage.get(trainee.getId()));
//    }
//
//    @Test
//    void shouldRejectDuplicateId() {
//        traineeDao.create(trainee);
//
//        Trainee duplicate = new Trainee(
//                trainee.getId(),
//                "Juan",
//                "Perez",
//                "Juan.Perez",
//                "Abc1234567",
//                true,
//                null,
//                null
//        );
//
//        assertThrows(IllegalArgumentException.class, () -> traineeDao.create(duplicate));
//        assertEquals(1, storage.size());
//        assertSame(trainee, storage.get(trainee.getId()));
//    }
//
//    @Test
//    void shouldFindTraineeById() {
//        storage.put(trainee.getId(), trainee);
//        assertSame(trainee, traineeDao.findById(trainee.getId()).orElseThrow());
//    }
//
//    @Test
//    void shouldReturnEmptyWhenIdDoesNotExist() {
//        assertTrue(traineeDao.findById(UUID.randomUUID()).isEmpty());
//    }
//
//    @Test
//    void shouldFindTraineeByUsername() {
//        storage.put(trainee.getId(), trainee);
//        assertSame(trainee, traineeDao.findByUsername("Felipe.Gomez").orElseThrow());
//    }
//
//    @Test
//    void shouldReturnEmptyWhenUsernameDoesNotExist() {
//        assertTrue(traineeDao.findByUsername("Unknown.User").isEmpty());
//    }
//
//    @Test
//    void shouldFindAllTrainees() {
//
//        Trainee secondTrainee = new Trainee(
//                UUID.randomUUID(),
//                "Maria",
//                "Lopez",
//                "Maria.Lopez",
//                "Abc1234567",
//                true,
//                null,
//                null
//        );
//
//        storage.put(trainee.getId(), trainee);
//        storage.put(secondTrainee.getId(), secondTrainee);
//
//        var result = traineeDao.findAll();
//
//        assertEquals(2, result.size());
//        assertTrue(result.contains(trainee));
//        assertTrue(result.contains(secondTrainee));
//    }
//
//    @Test
//    void shouldReturnEmptyListWhenStorageIsEmpty() {
//
//        assertTrue(traineeDao.findAll().isEmpty());
//    }
//
//    @Test
//    void shouldUpdateTrainee() {
//
//        storage.put(trainee.getId(), trainee);
//
//        Trainee updated = new Trainee(
//                trainee.getId(),
//                "Carlos",
//                "Gomez",
//                trainee.getUsername(),
//                trainee.getPassword(),
//                false,
//                trainee.getDateOfBirth(),
//                "Bogota"
//        );
//
//        traineeDao.update(updated);
//
//        Trainee result = storage.get(trainee.getId());
//
//        assertEquals(1, storage.size());
//        assertEquals("Carlos", result.getFirstName());
//        assertEquals("Bogota", result.getAddress());
//        assertFalse(result.isActive());
//        assertEquals(trainee.getId(), result.getId());
//    }
//
//    @Test
//    void shouldRejectUpdateWhenIdDoesNotExist() {
//        assertThrows(NoSuchElementException.class, () -> traineeDao.update(trainee));
//        assertTrue(storage.isEmpty());
//    }
//
//    @Test
//    void shouldDeleteTrainee() {
//        storage.put(trainee.getId(), trainee);
//
//        assertTrue(traineeDao.deleteById(trainee.getId()));
//        assertFalse(storage.containsKey(trainee.getId()));
//        assertTrue(storage.isEmpty());
//    }
//
//    @Test
//    void shouldReturnFalseWhenDeletingNonexistentTrainee() {
//        assertFalse(traineeDao.deleteById(UUID.randomUUID()));
//    }
//}
