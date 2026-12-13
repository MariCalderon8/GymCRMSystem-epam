package dao;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.model.*;

import config.PersistenceTestTC;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TraineeDaoTest extends PersistenceTestTC {

    private TraineeDao traineeDao;
    private Trainee trainee;

    @BeforeEach
    void setUp() {
        traineeDao = context.getBean(TraineeDao.class);
        trainee = new Trainee(new User("Felipe", "Gomez", "Felipe.Gomez", "Abc1234567"), LocalDate.of(2000, 5, 15), "Armenia");
    }

    @Test
    void shouldCreateTrainee() {
        traineeDao.create(trainee);
        flushAndClear();
        Trainee result = entityManager.find(Trainee.class, trainee.getId());

        assertNotNull(result);

        assertAll(
                () -> assertEquals(trainee.getId(), result.getId()),
                () -> assertEquals("Felipe.Gomez", result.getUser().getUsername()),
                () -> assertEquals(trainee.getDateOfBirth(), result.getDateOfBirth()),
                () -> assertEquals("Armenia", result.getAddress())
        );
    }

    @Test
    void shouldFindTraineeById() {
        entityManager.persist(trainee);
        flushAndClear();
        Trainee result = traineeDao.findById(trainee.getId()).orElseThrow();
        assertEquals(trainee.getId(), result.getId());
        assertEquals("Felipe.Gomez", result.getUser().getUsername());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        assertTrue(traineeDao.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void shouldFindTraineeByUsername() {
        entityManager.persist(trainee);
        flushAndClear();
        Trainee result = traineeDao.findByUsername("Felipe.Gomez").orElseThrow();

        assertEquals(trainee.getId(), result.getId());
        assertEquals("Felipe.Gomez", result.getUser().getUsername());
    }

    @Test
    void shouldReturnEmptyWhenUsernameDoesNotExist() {
        assertTrue(traineeDao.findByUsername("Unknown.User").isEmpty());
    }

    @Test
    void shouldFindAllTrainees() {
        Trainee secondTrainee = new Trainee(new User("Maria", "Lopez", "Maria.Lopez", "Xyz1234567"), null, null);
        entityManager.persist(trainee);
        entityManager.persist(secondTrainee);
        flushAndClear();
        List<Trainee> result = traineeDao.findAll();

        List<UUID> ids = result.stream()
                .map(Trainee::getId)
                .toList();

        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertTrue(ids.contains(trainee.getId())),
                () -> assertTrue(ids.contains(secondTrainee.getId()))
        );
    }

    @Test
    void shouldReturnEmptyListWhenStorageIsEmpty() {
        assertTrue(traineeDao.findAll().isEmpty());
    }

    @Test
    void shouldUpdateTrainee() {
        entityManager.persist(trainee);
        flushAndClear();
        Trainee existing = traineeDao.findById(trainee.getId()).orElseThrow();
        existing.getUser().setFirstName("Carlos");
        existing.getUser().setActive(false);
        existing.setAddress("Bogota");
        existing.setDateOfBirth(LocalDate.of(2000, 6, 20));
        flushAndClear();

        Trainee result = entityManager.find(Trainee.class, trainee.getId());

        assertAll(
                () -> assertEquals(trainee.getId(), result.getId()),
                () -> assertEquals("Carlos", result.getUser().getFirstName()),
                () -> assertEquals("Bogota", result.getAddress()),
                () -> assertEquals(LocalDate.of(2000, 6, 20), result.getDateOfBirth()),
                () -> assertFalse(result.getUser().isActive()),
                () -> assertEquals("Felipe.Gomez", result.getUser().getUsername())
        );
    }

    @Test
    void shouldRejectDuplicateUsername() {
        entityManager.persist(trainee);
        entityManager.flush();

        Trainee duplicate = new Trainee(new User("Juan", "Perez", "Felipe.Gomez", "Xyz1234567"), null, null);

        assertThrows(PersistenceException.class, () -> {
            traineeDao.create(duplicate);
            entityManager.flush();
        });
    }

    @Test
    void shouldDeleteTrainee() {
        entityManager.persist(trainee);
        flushAndClear();

        assertTrue(traineeDao.deleteByUsername("Felipe.Gomez"));
        flushAndClear();

        assertNull(entityManager.find(Trainee.class, trainee.getId()));
        assertNull(entityManager.find(User.class, trainee.getUser().getId()));
    }

    @Test
    void shouldReturnFalseWhenDeletingNonexistentTrainee() {
        assertFalse(traineeDao.deleteByUsername("Unknown.User"));
    }

    @Test
    void shouldDeleteTraineeWithRelatedEntities() {
        TrainingType type = createTrainingType();
        Trainer trainer = createTrainer("Carlos", "Perez", type);
        entityManager.persist(trainee);
        Training training = new Training(trainee, trainer, "Fitness session", type, LocalDateTime.of(2026, 11, 25, 8, 0), 60);
        entityManager.persist(training);
        entityManager.persist(new TraineeTrainer(trainee, trainer));
        flushAndClear();

        assertTrue(traineeDao.deleteByUsername("Felipe.Gomez"));
        flushAndClear();

        assertAll(
                () -> assertNull(entityManager.find(Trainee.class, trainee.getId())),
                () -> assertNull(entityManager.find(User.class, trainee.getUser().getId())),
                () -> assertNull(entityManager.find(Training.class, training.getId())),
                () -> assertEquals(0L, countAssignments(trainee.getId())),
                () -> assertNotNull(entityManager.find(Trainer.class, trainer.getId())),
                () -> assertNotNull(entityManager.find(User.class, trainer.getUser().getId())),
                () -> assertNotNull(entityManager.find(TrainingType.class, type.getId()))
        );
    }

    @Test
    void shouldPersistTrainerAssignments() {
        TrainingType type = createTrainingType();

        Trainer first = createTrainer("Carlos", "Perez", type);
        Trainer second = createTrainer("Maria", "Lopez", type);
        Trainer third = createTrainer("Ana", "Torres", type);

        entityManager.persist(trainee);
        trainee.updateTrainers(List.of(first, second));
        flushAndClear();
        Trainee existing = traineeDao.findById(trainee.getId()).orElseThrow();
        assertEquals(2, existing.getTrainers().size());

        Trainer secondTrainer = entityManager.find(Trainer.class, second.getId());
        Trainer thirdTrainer = entityManager.find(Trainer.class, third.getId());
        existing.updateTrainers(List.of(secondTrainer, thirdTrainer));
        flushAndClear();

        Trainee result = traineeDao.findById(trainee.getId()).orElseThrow();

        List<UUID> ids = result.getTrainers().stream()
                .map(Trainer::getId)
                .toList();

        assertAll(
                () -> assertEquals(2, ids.size()),
                () -> assertFalse(ids.contains(first.getId())),
                () -> assertTrue(ids.contains(second.getId())),
                () -> assertTrue(ids.contains(third.getId())),
                () -> assertNotNull(entityManager.find(Trainer.class, first.getId()))
        );
    }

    @Test
    void shouldRemoveAllTrainerAssignments() {
        TrainingType type = createTrainingType();
        Trainer trainer = createTrainer("Carlos", "Perez", type);
        entityManager.persist(trainee);
        trainee.updateTrainers(List.of(trainer));
        flushAndClear();

        Trainee existing = traineeDao.findById(trainee.getId()).orElseThrow();

        assertEquals(1, existing.getTrainers().size());

        existing.updateTrainers(List.of());
        flushAndClear();

        assertEquals(0L, countAssignments(trainee.getId()));
        assertNotNull(entityManager.find(Trainer.class, trainer.getId()));
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private TrainingType createTrainingType() {
        UUID id = UUID.randomUUID();

        entityManager.createNativeQuery("""
                INSERT INTO training_types (id, name)
                VALUES (:id, :name)
                """)
                .setParameter("id", id)
                .setParameter("name", "Fitness")
                .executeUpdate();

        return entityManager.find(TrainingType.class, id);
    }

    private Trainer createTrainer(String firstName, String lastName,
                                  TrainingType specialization) {
        Trainer trainer = new Trainer(new User(firstName, lastName, firstName + "." + lastName, firstName + "1234567"), specialization);
        entityManager.persist(trainer);
        return trainer;
    }

    private long countAssignments(UUID traineeId) {
        Number count = (Number) entityManager.createNativeQuery("""
                SELECT COUNT(*) FROM trainee_trainers
                WHERE trainee_id = :traineeId
                """)
                .setParameter("traineeId", traineeId)
                .getSingleResult();

        return count.longValue();
    }
}
