package service;

import com.epam.training.gym.dao.impl.TraineeDaoImpl;
import com.epam.training.gym.dao.impl.TrainerDaoImpl;
import com.epam.training.gym.dao.impl.TrainingDaoImpl;
import com.epam.training.gym.model.*;

import com.epam.training.gym.service.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class TrainingServiceTest {

    private TrainingService trainingService;
    private Map<UUID, Training> storage;

    private Trainee trainee;
    private Trainer trainer;
    private Training training;
    private TrainingType trainingType;
    private LocalDateTime trainingDate;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();

        TraineeDaoImpl traineeDao = new TraineeDaoImpl();
        traineeDao.setStorage(new HashMap<>());

        TrainerDaoImpl trainerDao = new TrainerDaoImpl();
        trainerDao.setStorage(new HashMap<>());

        TrainingDaoImpl trainingDao = new TrainingDaoImpl();
        trainingDao.setStorage(storage);

        trainingService = new TrainingService();
        trainingService.setTraineeDao(traineeDao);
        trainingService.setTrainerDao(trainerDao);
        trainingService.setTrainingDao(trainingDao);

        trainingType = new TrainingType(UUID.randomUUID(), "Fitness");
        trainingDate = LocalDateTime.of(2026, 12, 10, 8, 0);
        trainee = new Trainee(
                UUID.randomUUID(),
                "Felipe",
                "Gomez",
                "Felipe.Gomez",
                "Abc1234567",
                true,
                null,
                null
        );

        trainer = new Trainer(
                UUID.randomUUID(),
                "Carlos",
                "Perez",
                "Carlos.Perez",
                "Abc1234567",
                true,
                trainingType
        );

        traineeDao.create(trainee);
        trainerDao.create(trainer);

        training = new Training(
                UUID.randomUUID(),
                trainee.getUserId(),
                trainer.getUserId(),
                "Morning fitness",
                trainingType,
                trainingDate,
                60
        );

        storage.put(training.getID(), training);
    }

    @Test
    void shouldCreateTraining() {
        Training result = trainingService.create(
                trainee.getUserId(),
                trainer.getUserId(),
                "Fitness session",
                trainingType,
                trainingDate,
                45
        );

        assertNotNull(result.getID());
        assertEquals(trainee.getUserId(), result.getTraineeId());
        assertEquals(trainer.getUserId(), result.getTrainerId());
        assertEquals("Fitness session", result.getTrainingName());
        assertSame(trainingType, result.getTrainingType());
        assertEquals(trainingDate, result.getTrainingDate());
        assertEquals(45, result.getTrainingDuration());
        assertSame(result, storage.get(result.getID()));
        assertEquals(2, storage.size());
    }

    @Test
    void shouldFindTrainingById() {
        assertSame(training, trainingService.findById(training.getID()));
    }

    @Test
    void shouldFindAllTrainings() {
        var result = trainingService.findAll();

        assertEquals(1, result.size());
        assertTrue(result.contains(training));
    }

    @Test
    void shouldRejectNonexistentTraining() {
        assertThrows(NoSuchElementException.class, () -> trainingService.findById(UUID.randomUUID()));
    }

    @Test
    void shouldRejectNonexistentTrainee() {
        assertThrows(
                NoSuchElementException.class,
                () -> trainingService.create(
                        UUID.randomUUID(),
                        trainer.getUserId(),
                        "Fitness session",
                        trainingType,
                        trainingDate,
                        60
                )
        );
        assertEquals(1, storage.size());
    }

    @Test
    void shouldRejectNonexistentTrainer() {
        assertThrows(
                NoSuchElementException.class,
                () -> trainingService.create(
                        trainee.getUserId(),
                        UUID.randomUUID(),
                        "Fitness session",
                        trainingType,
                        trainingDate,
                        60
                )
        );
        assertEquals(1, storage.size());
    }

    @Test
    void shouldRejectInvalidDuration() {
        assertThrows(
                IllegalArgumentException.class,
                () -> trainingService.create(
                        trainee.getUserId(),
                        trainer.getUserId(),
                        "Fitness session",
                        trainingType,
                        trainingDate,
                        -10
                )
        );
        assertEquals(1, storage.size());
    }

    @Test
    void shouldRejectMissingTrainingName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> trainingService.create(
                        trainee.getUserId(),
                        trainer.getUserId(),
                        "",
                        trainingType,
                        trainingDate,
                        60
                )
        );

        assertEquals(1, storage.size());
    }

    @Test
    void shouldRejectMissingTrainingType() {
        assertThrows(
                IllegalArgumentException.class,
                () -> trainingService.create(
                        trainee.getUserId(),
                        trainer.getUserId(),
                        "Fitness session",
                        null,
                        trainingDate,
                        60
                )
        );

        assertEquals(1, storage.size());
    }

    @Test
    void shouldRejectMissingTrainingDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> trainingService.create(
                        trainee.getUserId(),
                        trainer.getUserId(),
                        "Fitness session",
                        trainingType,
                        null,
                        60
                )
        );

        assertEquals(1, storage.size());
    }
}