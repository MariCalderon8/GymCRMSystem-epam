package service;

import com.epam.training.gym.dao.TrainingDao;
import com.epam.training.gym.dao.impl.TraineeDaoImpl;
import com.epam.training.gym.dao.impl.TrainerDaoImpl;
import com.epam.training.gym.dao.impl.TrainingDaoImpl;
import com.epam.training.gym.model.*;

import com.epam.training.gym.service.TraineeService;
import com.epam.training.gym.service.TrainerService;
import com.epam.training.gym.service.TrainingService;
import com.epam.training.gym.service.TrainingTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TrainingServiceTest {

    private TrainingDao trainingDao;
    private TraineeService traineeService;
    private TrainerService trainerService;
    private TrainingTypeService trainingTypeService;
    private TrainingService service;
    private UUID traineeId;
    private UUID trainerId;
    private UUID typeId;
    private UUID trainingId;
    private Trainee trainee;
    private Trainer trainer;
    private TrainingType type;
    private Training training;
    private final LocalDateTime date = LocalDateTime.of(2026, 12, 10, 9, 30);

    @BeforeEach
    void setUp() {
        trainingDao = mock(TrainingDao.class);
        traineeService = mock(TraineeService.class);
        trainerService = mock(TrainerService.class);
        trainingTypeService = mock(TrainingTypeService.class);
        service = new TrainingService();
        service.setTrainingDao(trainingDao);
        service.setTraineeService(traineeService);
        service.setTrainerService(trainerService);
        service.setTrainingTypeService(trainingTypeService);
        traineeId = UUID.randomUUID();
        trainerId = UUID.randomUUID();
        typeId = UUID.randomUUID();
        trainingId = UUID.randomUUID();
        type = mock(TrainingType.class);
        trainee = new Trainee(new User("Felipe", "Gomez", "Felipe.Gomez", "Abc1234567"), null, null);
        trainer = new Trainer(new User("Ana", "Gomez", "Ana.Gomez", "Abc1234567"), type);
        training = new Training(trainee, trainer, "Fitness session", type, date, 60);
        when(traineeService.findById(traineeId)).thenReturn(trainee);
        when(trainerService.findById(trainerId)).thenReturn(trainer);
        when(trainingTypeService.findById(typeId)).thenReturn(type);
    }

    @Test
    void shouldCreateTraining() {
        when(trainingDao.create(any(Training.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Training result = service.create(traineeId, trainerId, "Fitness session", typeId, date, 60);
        assertAll(
                () -> assertSame(trainee, result.getTrainee()),
                () -> assertSame(trainer, result.getTrainer()),
                () -> assertSame(type, result.getTrainingType()),
                () -> assertEquals("Fitness session", result.getTrainingName()),
                () -> assertEquals(date, result.getTrainingDate()),
                () -> assertEquals(60, result.getTrainingDuration()));
        verify(trainingDao).create(same(result));
    }

    @Test
    void shouldRejectMissingTrainee() {
        when(traineeService.findById(traineeId)).thenThrow(new NoSuchElementException());
        assertThrows(NoSuchElementException.class,
                () -> service.create(traineeId, trainerId, "Fitness session", typeId, date, 60));
        verify(trainingDao, never()).create(any(Training.class));
    }

    @Test
    void shouldRejectMissingTrainer() {
        when(trainerService.findById(trainerId)).thenThrow(new NoSuchElementException());
        assertThrows(NoSuchElementException.class,
                () -> service.create(traineeId, trainerId, "Fitness session", typeId, date, 60));
        verify(trainingDao, never()).create(any(Training.class));
    }

    @Test
    void shouldRejectMissingTrainingType() {
        when(trainingTypeService.findById(typeId)).thenThrow(new NoSuchElementException());
        assertThrows(NoSuchElementException.class,
                () -> service.create(traineeId, trainerId, "Fitness session", typeId, date, 60));
        verify(trainingDao, never()).create(any(Training.class));
    }

    @Test
    void shouldRejectEmptyTrainingName() {
        for (String name : new String[]{null, "", "   "}) {
            assertThrows(IllegalArgumentException.class,
                    () -> service.create(traineeId, trainerId, name, typeId, date, 60));
        }
        verify(trainingDao, never()).create(any(Training.class));
    }

    @Test
    void shouldRejectNullTrainingType() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create(traineeId, trainerId, "Fitness session", null, date, 60));
        verify(trainingDao, never()).create(any(Training.class));
    }

    @Test
    void shouldRejectNullTrainingDate() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create(traineeId, trainerId, "Fitness session", typeId, null, 60));
        verify(trainingDao, never()).create(any(Training.class));
    }

    @Test
    void shouldRejectNonPositiveDuration() {
        for (int duration : new int[]{0, -1}) {
            assertThrows(IllegalArgumentException.class,
                    () -> service.create(traineeId, trainerId, "Fitness session", typeId, date, duration));
        }
        verify(trainingDao, never()).create(any(Training.class));
    }

    @Test
    void shouldFindTrainingById() {
        when(trainingDao.findById(trainingId)).thenReturn(Optional.of(training));
        assertSame(training, service.findById(trainingId));
    }

    @Test
    void shouldRejectMissingTrainingById() {
        when(trainingDao.findById(trainingId)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.findById(trainingId));
    }

    @Test
    void shouldFindAllTrainings() {
        when(trainingDao.findAll()).thenReturn(List.of(training));
        assertEquals(List.of(training), service.findAll());
    }

    @Test
    void shouldFindTraineeTrainingsByCriteria() {
        LocalDate fromDate = LocalDate.of(2026, 11, 25);
        LocalDate toDate = LocalDate.of(2026, 11, 30);
        Training training = mock(Training.class);

        when(trainingDao.findTraineeTrainings("Felipito.Perez", fromDate, toDate, "Garcia", "Fitness")).thenReturn(List.of(training));

        assertEquals(List.of(training), service.findTraineeTrainings("Felipito.Perez", fromDate, toDate, "Garcia", "Fitness"));
    }

    @Test
    void shouldFindTrainerTrainingsByCriteria() {
        LocalDate fromDate = LocalDate.of(2026, 11, 25);
        LocalDate toDate = LocalDate.of(2026, 11, 30);
        Training training = mock(Training.class);

        when(trainingDao.findTrainerTrainings("Fulanito.Garcia", fromDate, toDate, "Felipito")).thenReturn(List.of(training));

        assertEquals(List.of(training), service.findTrainerTrainings("Fulanito.Garcia", fromDate, toDate, "Felipito"));
    }

    @Test
    void shouldFindTraineeTrainingsWithoutOptionalCriteria() {
        Training training = mock(Training.class);

        when(trainingDao.findTraineeTrainings("Felipito.Perez", null, null, null, null)).thenReturn(List.of(training));

        assertEquals(List.of(training), service.findTraineeTrainings("Felipito.Perez", null, null, null, null));
    }

    @Test
    void shouldFindTrainerTrainingsWithoutOptionalCriteria() {
        Training training = mock(Training.class);

        when(trainingDao.findTrainerTrainings("Fulanito.Garcia", null, null, null)).thenReturn(List.of(training));

        assertEquals(List.of(training), service.findTrainerTrainings("Fulanito.Garcia", null, null, null));
    }
}