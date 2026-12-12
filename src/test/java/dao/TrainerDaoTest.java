//package dao;
//
//import com.epam.training.gym.dao.impl.TrainerDaoImpl;
//import com.epam.training.gym.model.Trainer;
//import com.epam.training.gym.model.TrainingType;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.HashMap;
//import java.util.Map;
//import java.util.NoSuchElementException;
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class TrainerDaoTest {
//
//    private TrainerDaoImpl trainerDao;
//    private Map<UUID, Trainer> storage;
//    private Trainer trainer;
//    private TrainingType specialization;
//
//    @BeforeEach
//    void setUp() {
//        storage = new HashMap<>();
//        trainerDao = new TrainerDaoImpl();
//        trainerDao.setStorage(storage);
//        specialization = new TrainingType(UUID.randomUUID(), "Fitness");
//        trainer = new Trainer(
//                UUID.randomUUID(),
//                "Carlos",
//                "Perez",
//                "Carlos.Perez",
//                "Abc1234567",
//                true,
//                specialization
//        );
//    }
//
//    @Test
//    void shouldCreateTrainer() {
//        trainerDao.create(trainer);
//
//        assertEquals(1, storage.size());
//        assertSame(trainer, storage.get(trainer.getId()));
//    }
//
//    @Test
//    void shouldRejectDuplicateId() {
//        trainerDao.create(trainer);
//
//        Trainer duplicate = new Trainer(
//                trainer.getId(),
//                "Juan",
//                "Gomez",
//                "Juan.Gomez",
//                "Abc1234567",
//                true,
//                specialization
//        );
//
//        assertThrows(IllegalArgumentException.class, () -> trainerDao.create(duplicate));
//        assertEquals(1, storage.size());
//        assertSame(trainer, storage.get(trainer.getId()));
//    }
//
//    @Test
//    void shouldFindTrainerById() {
//        storage.put(trainer.getId(), trainer);
//        assertSame(trainer, trainerDao.findById(trainer.getId()).orElseThrow());
//    }
//
//    @Test
//    void shouldReturnEmptyWhenIdDoesNotExist() {
//        assertTrue(trainerDao.findById(UUID.randomUUID()).isEmpty());
//    }
//
//    @Test
//    void shouldFindTrainerByUsername() {
//        storage.put(trainer.getId(), trainer);
//        assertSame(trainer, trainerDao.findByUsername("Carlos.Perez").orElseThrow());
//    }
//
//    @Test
//    void shouldReturnEmptyWhenUsernameDoesNotExist() {
//        assertTrue(trainerDao.findByUsername("Unknown.User").isEmpty());
//    }
//
//    @Test
//    void shouldFindAllTrainers() {
//
//        Trainer secondTrainer = new Trainer(
//                UUID.randomUUID(),
//                "Maria",
//                "Lopez",
//                "Maria.Lopez",
//                "Abc1234567",
//                true,
//                specialization
//        );
//
//        storage.put(trainer.getId(), trainer);
//        storage.put(secondTrainer.getId(), secondTrainer);
//
//        var result = trainerDao.findAll();
//
//        assertEquals(2, result.size());
//        assertTrue(result.contains(trainer));
//        assertTrue(result.contains(secondTrainer));
//    }
//
//    @Test
//    void shouldReturnEmptyListWhenStorageIsEmpty() {
//        assertTrue(trainerDao.findAll().isEmpty());
//    }
//
//    @Test
//    void shouldUpdateTrainer() {
//        storage.put(trainer.getId(), trainer);
//        Trainer updated = new Trainer(
//                trainer.getId(),
//                "Felipe",
//                "Perez",
//                trainer.getUsername(),
//                trainer.getPassword(),
//                false,
//                specialization
//        );
//        trainerDao.update(updated);
//        Trainer result = storage.get(trainer.getId());
//
//        assertEquals(1, storage.size());
//        assertEquals("Felipe", result.getFirstName());
//        assertFalse(result.isActive());
//        assertEquals(trainer.getId(), result.getId());
//        assertSame(specialization, result.getSpecialization());
//    }
//
//    @Test
//    void shouldRejectUpdateWhenIdDoesNotExist() {
//        assertThrows(NoSuchElementException.class, () -> trainerDao.update(trainer));
//        assertTrue(storage.isEmpty());
//    }
//}