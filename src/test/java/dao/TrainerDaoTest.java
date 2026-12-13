package dao;

import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.model.*;

import config.PersistenceTestTC;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class TrainerDaoTest extends PersistenceTestTC {

    private TrainerDao trainerDao;
    private Trainer trainer;
    private TrainingType specialization;

    @BeforeEach
    void setUp() {
        trainerDao = context.getBean(TrainerDao.class);
        UUID specializationId = UUID.randomUUID();
        entityManager.createNativeQuery("""
                INSERT INTO training_types (id, name)
                VALUES (:id, :name)
                """)
                .setParameter("id", specializationId)
                .setParameter("name", "Fitness")
                .executeUpdate();

        specialization = entityManager.find(TrainingType.class, specializationId);
        trainer = new Trainer(new User("Carlos", "Perez", "Carlos.Perez", "Abc1234567"), specialization);
    }

    @Test
    void shouldCreateTrainer() {
        trainerDao.create(trainer);
        entityManager.flush();
        entityManager.clear();

        Trainer result = entityManager.find(Trainer.class, trainer.getId());

        assertNotNull(result);
        assertAll(
                () -> assertEquals(trainer.getId(), result.getId()),
                () -> assertEquals("Carlos.Perez", result.getUser().getUsername()),
                () -> assertEquals(specialization.getId(), result.getSpecialization().getId())
        );
    }

    @Test
    void shouldFindTrainerById() {
        entityManager.persist(trainer);
        entityManager.flush();
        entityManager.clear();

        Trainer result = trainerDao.findById(trainer.getId()).orElseThrow();

        assertEquals(trainer.getId(), result.getId());
        assertEquals("Carlos.Perez", result.getUser().getUsername());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        assertTrue(trainerDao.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void shouldFindTrainerByUsername() {
        entityManager.persist(trainer);
        entityManager.flush();
        entityManager.clear();

        Trainer result = trainerDao.findByUsername("Carlos.Perez").orElseThrow();

        assertEquals(trainer.getId(), result.getId());
        assertEquals("Carlos.Perez", result.getUser().getUsername());
    }

    @Test
    void shouldReturnEmptyWhenUsernameDoesNotExist() {
        assertTrue(trainerDao.findByUsername("Unknown.User").isEmpty());
    }

    @Test
    void shouldFindAllTrainers() {
        Trainer secondTrainer = new Trainer(new User("Maria", "Lopez", "Maria.Lopez", "Xyz1234567"), specialization);
        entityManager.persist(trainer);
        entityManager.persist(secondTrainer);
        entityManager.flush();
        entityManager.clear();

        List<Trainer> result = trainerDao.findAll();
        List<UUID> ids = result.stream()
                .map(Trainer::getId)
                .toList();

        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertTrue(ids.contains(trainer.getId())),
                () -> assertTrue(ids.contains(secondTrainer.getId()))
        );
    }

    @Test
    void shouldReturnEmptyListWhenStorageIsEmpty() {
        assertTrue(trainerDao.findAll().isEmpty());
    }

    @Test
    void shouldUpdateTrainer() {
        entityManager.persist(trainer);
        entityManager.flush();
        entityManager.clear();

        Trainer existing = trainerDao.findById(trainer.getId()).orElseThrow();
        existing.getUser().setFirstName("Felipe");
        existing.getUser().setActive(false);

        entityManager.flush();
        entityManager.clear();

        Trainer result = entityManager.find(Trainer.class, trainer.getId());

        assertAll(
                () -> assertEquals(trainer.getId(), result.getId()),
                () -> assertEquals("Felipe", result.getUser().getFirstName()),
                () -> assertFalse(result.getUser().isActive()),
                () -> assertEquals(specialization.getId(), result.getSpecialization().getId())
        );
    }

    @Test
    void shouldRejectDuplicateUsername() {
        entityManager.persist(trainer);
        entityManager.flush();

        Trainer duplicate = new Trainer(new User("Juan", "Gomez", "Carlos.Perez", "Xyz1234567"), specialization);

        assertThrows(PersistenceException.class, () -> {
            trainerDao.create(duplicate);
            entityManager.flush();
        });
    }

    @Test
    void shouldFindUnassignedTrainersByTraineeId() {
        Trainee trainee = new Trainee(new User("Felipe", "Gomez", "Felipe.Gomez", "Def1234567"), null, null);
        Trainer available = new Trainer(new User("Maria", "Lopez", "Maria.Lopez", "Xyz1234567"), specialization);
        Trainer inactive = new Trainer(new User("Ana", "Torres", "Ana.Torres", "Mno1234567"), specialization);
        inactive.getUser().setActive(false);

        entityManager.persist(trainee);
        entityManager.persist(trainer);
        entityManager.persist(available);
        entityManager.persist(inactive);
        entityManager.persist(new TraineeTrainer(trainee, trainer));
        entityManager.flush();
        entityManager.clear();
        List<Trainer> result = trainerDao.findUnassignedByTraineeId(trainee.getId());

        assertEquals(1, result.size());
        assertEquals(available.getId(), result.getFirst().getId());
    }

    @Test
    void shouldReturnEmptyWhenNoUnassignedTrainersExist() {
        Trainee trainee = new Trainee(new User("Felipe", "Gomez", "Felipe.Gomez", "Def1234567"), null, null);
        entityManager.persist(trainee);
        entityManager.persist(trainer);
        entityManager.persist(new TraineeTrainer(trainee, trainer));
        entityManager.flush();
        entityManager.clear();

        assertTrue(trainerDao.findUnassignedByTraineeId(trainee.getId()).isEmpty());
    }
}