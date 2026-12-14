package service;

import com.epam.training.gym.dao.impl.TraineeDaoImpl;
import com.epam.training.gym.dao.impl.TrainerDaoImpl;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.TrainingType;

import com.epam.training.gym.service.TrainerService;
import com.epam.training.gym.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class TrainerServiceTest {

    private TrainerService trainerService;
    private Map<UUID, Trainer> storage;
    private Trainer trainer;
    private TrainingType specialization;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();

        TrainerDaoImpl trainerDao = new TrainerDaoImpl();
        trainerDao.setStorage(storage);

        TraineeDaoImpl traineeDao = new TraineeDaoImpl();
        traineeDao.setStorage(new HashMap<>());

        UserService userService = new UserService();
        userService.setTraineeDao(traineeDao);
        userService.setTrainerDao(trainerDao);

        trainerService = new TrainerService();
        trainerService.setTrainerDao(trainerDao);
        trainerService.setUserService(userService);

        specialization = new TrainingType(UUID.randomUUID(), "Fitness");
        trainer = new Trainer(
                UUID.randomUUID(),
                "Carlos",
                "Perez",
                "Carlos.Perez",
                "Abc1234567",
                true,
                specialization
        );
        storage.put(trainer.getUserId(), trainer);
    }

    @Test
    void shouldCreateTrainer() {
        Trainer result = trainerService.create(
                "Maria",
                "Lopez",
                specialization
        );

        assertNotNull(result.getUserId());
        assertEquals("Maria.Lopez", result.getUsername());
        assertEquals(10, result.getPassword().length());
        assertEquals("Maria", result.getFirstName());
        assertEquals("Lopez", result.getLastName());
        assertSame(specialization, result.getSpecialization());
        assertTrue(result.isActive());
        assertSame(result, storage.get(result.getUserId()));
    }

    @Test
    void shouldFindTrainerById() {
        assertSame(trainer, trainerService.findById(trainer.getUserId()));
    }

    @Test
    void shouldFindTrainerByUsername() {
        assertSame(trainer, trainerService.findByUsername("Carlos.Perez"));
    }

    @Test
    void shouldFindAllTrainers() {
        var result = trainerService.findAll();

        assertEquals(1, result.size());
        assertTrue(result.contains(trainer));
    }

    @Test
    void shouldUpdateTrainer() {
        Trainer result = trainerService.update(
                trainer.getUserId(),
                "Felipe",
                "Gomez",
                false
        );

        assertEquals(trainer.getUserId(), result.getUserId());
        assertEquals(trainer.getUsername(), result.getUsername());
        assertEquals(trainer.getPassword(), result.getPassword());
        assertSame(specialization, result.getSpecialization());

        assertEquals("Felipe", result.getFirstName());
        assertEquals("Gomez", result.getLastName());
        assertFalse(result.isActive());

        assertSame(result, storage.get(trainer.getUserId()));
        assertEquals(1, storage.size());
    }

    @Test
    void shouldRejectNonexistentTrainer() {
        assertAll(
                () -> assertThrows(NoSuchElementException.class, () -> trainerService.findById(UUID.randomUUID())),
                () -> assertThrows(NoSuchElementException.class, () -> trainerService.findByUsername("Unknown.User"))
        );
    }

    @Test
    void shouldRejectMissingSpecialization() {
        assertThrows(NullPointerException.class, () -> trainerService.create("Maria", "Lopez", null));
        assertEquals(1, storage.size());
    }
}