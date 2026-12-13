package dao;

import com.epam.training.gym.dao.TrainingDao;
import com.epam.training.gym.model.*;

import config.PersistenceTestTC;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class TrainingDaoTest extends PersistenceTestTC {

    private TrainingDao trainingDao;
    private Training training;
    private TrainingType trainingType;
    private Trainee trainee;
    private Trainer trainer;

    @BeforeEach
    void setUp() {
        trainingDao = context.getBean(TrainingDao.class);
        trainingType = createTrainingType("Fitness");
        trainee = createTrainee("Felipe", "Gomez");
        trainer = createTrainer("Carlos", "Perez");
        training = new Training(trainee, trainer, "Morning fitness", trainingType, LocalDateTime.of(2026, 12, 2, 8, 0), 60);
    }

    @Test
    void shouldCreateTraining() {
        trainingDao.create(training);
        flushAndClear();
        Training result = entityManager.find(Training.class, training.getId());

        assertNotNull(result);
        assertAll(
                () -> assertEquals(training.getId(), result.getId()),
                () -> assertEquals("Morning fitness", result.getTrainingName()),
                () -> assertEquals(training.getTrainingDate(), result.getTrainingDate()),
                () -> assertEquals(60, result.getTrainingDuration()),
                () -> assertEquals(trainee.getId(), result.getTrainee().getId()),
                () -> assertEquals(trainer.getId(), result.getTrainer().getId()),
                () -> assertEquals(trainingType.getId(), result.getTrainingType().getId())
        );
    }

    @Test
    void shouldFindTrainingById() {
        entityManager.persist(training);
        flushAndClear();

        Training result = trainingDao.findById(training.getId()).orElseThrow();

        assertEquals(training.getId(), result.getId());
        assertEquals("Morning fitness", result.getTrainingName());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        assertTrue(trainingDao.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void shouldFindAllTrainings() {
        Training secondTraining = new Training(trainee, trainer, "Afternoon fitness", trainingType, LocalDateTime.of(2026, 12, 3, 14, 0), 45);
        entityManager.persist(training);
        entityManager.persist(secondTraining);
        flushAndClear();

        List<Training> result = trainingDao.findAll();
        List<UUID> ids = getTrainingIds(result);
        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertTrue(ids.contains(training.getId())),
                () -> assertTrue(ids.contains(secondTraining.getId()))
        );
    }

    @Test
    void shouldReturnEmptyListWhenStorageIsEmpty() {
        assertTrue(trainingDao.findAll().isEmpty());
    }

    @Test
    void shouldFindTrainingsWithoutOptionalCriteria() {
        Trainee otherTrainee = createTrainee("Maria", "Lopez");
        Trainer otherTrainer = createTrainer("Ana", "Torres");
        entityManager.persist(training);

        persistTraining(
                otherTrainee, otherTrainer, trainingType,
                LocalDateTime.of(2026, 12, 2, 10, 0));

        flushAndClear();

        assertAll(
                () -> assertEquals(List.of(training.getId()), getTrainingIds(
                        trainingDao.findTraineeTrainings("Felipe.Gomez", null, null, null, null))),

                () -> assertEquals(List.of(training.getId()), getTrainingIds(
                        trainingDao.findTrainerTrainings("Carlos.Perez", null, null, null)))
        );
    }

    @Test
    void shouldFindTraineeTrainingsByCriteria() {
        Trainer otherTrainer = createTrainer("Ana", "Torres");
        Trainee otherTrainee = createTrainee("Maria", "Lopez");
        TrainingType yoga = createTrainingType("Yoga");

        entityManager.persist(training);

        Training lastDayTraining = persistTraining(trainee, trainer, trainingType, LocalDateTime.of(2026, 12, 3, 23, 59, 59));

        // Outside the date range.
        persistTraining(trainee, trainer, trainingType, LocalDateTime.of(2026, 12, 1, 23, 59));

        persistTraining(trainee, trainer, trainingType, LocalDateTime.of(2026, 12, 4, 0, 0));

        // Different trainer.
        persistTraining(trainee, otherTrainer, trainingType, LocalDateTime.of(2026, 12, 2, 10, 0));

        // Different training type.
        persistTraining(trainee, trainer, yoga, LocalDateTime.of(2026, 12, 2, 11, 0));

        // Different trainee.
        persistTraining(otherTrainee, trainer, trainingType, LocalDateTime.of(2026, 12, 2, 12, 0));

        flushAndClear();

        List<Training> result = trainingDao.findTraineeTrainings("Felipe.Gomez", LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 3), "PEREZ", "fitness");

        assertEquals(List.of(training.getId(), lastDayTraining.getId()), getTrainingIds(result));
    }

    @Test
    void shouldFindTrainerTrainingsByCriteria() {
        Trainee otherTrainee = createTrainee("Maria", "Lopez");
        Trainer otherTrainer = createTrainer("Ana", "Torres");

        entityManager.persist(training);

        // Different trainee.
        persistTraining(otherTrainee, trainer, trainingType, LocalDateTime.of(2026, 12, 2, 10, 0));

        // Different trainer.
        persistTraining(trainee, otherTrainer, trainingType, LocalDateTime.of(2026, 12, 2, 11, 0));

        // Outside the date range.
        persistTraining(trainee, trainer, trainingType, LocalDateTime.of(2026, 12, 4, 8, 0));

        flushAndClear();

        List<Training> result = trainingDao.findTrainerTrainings("Carlos.Perez", LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 3), "GOMEZ");

        assertEquals(List.of(training.getId()), getTrainingIds(result));
    }

    @Test
    void shouldReturnEmptyWhenCriteriaDoNotMatch() {
        entityManager.persist(training);
        flushAndClear();

        assertAll(
                () -> assertTrue(trainingDao.findTraineeTrainings("Felipe.Gomez", null, null, null, "Yoga")
                        .isEmpty()),

                () -> assertTrue(trainingDao.findTrainerTrainings("Carlos.Perez", null, null, "Unknown")
                        .isEmpty())
        );
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private TrainingType createTrainingType(String name) {
        UUID id = UUID.randomUUID();

        entityManager.createNativeQuery("""
                INSERT INTO training_types (id, name)
                VALUES (:id, :name)
                """)
                .setParameter("id", id)
                .setParameter("name", name)
                .executeUpdate();

        return entityManager.find(TrainingType.class, id);
    }

    private Trainee createTrainee(String firstName, String lastName) {
        Trainee trainee = new Trainee(new User(firstName, lastName, firstName + "." + lastName, firstName + "1234567"), null, null);

        entityManager.persist(trainee);

        return trainee;
    }

    private Trainer createTrainer(String firstName, String lastName) {
        Trainer trainer = new Trainer(new User(firstName, lastName, firstName + "." + lastName, firstName + "1234567"), trainingType);
        entityManager.persist(trainer);
        return trainer;
    }

    private Training persistTraining(Trainee trainee, Trainer trainer, TrainingType type, LocalDateTime date) {
        Training training = new Training(trainee, trainer, "Training session", type, date, 60);
        entityManager.persist(training);
        return training;
    }

    private List<UUID> getTrainingIds(List<Training> trainings) {
        return trainings.stream()
                .map(Training::getId)
                .toList();
    }
}