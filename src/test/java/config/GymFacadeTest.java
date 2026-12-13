package config;

import com.epam.training.gym.facade.GymFacade;
import com.epam.training.gym.model.*;
import com.epam.training.gym.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GymFacadeTest {

    private UserService users;
    private TraineeService trainees;
    private TrainerService trainers;
    private TrainingService trainings;
    private TrainingTypeService types;
    private AuthenticationService authentication;
    private GymFacade gym;
    private final UUID id = UUID.randomUUID();
    private final UUID otherId = UUID.randomUUID();
    private final UUID typeId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        users = mock(UserService.class);
        trainees = mock(TraineeService.class);
        trainers = mock(TrainerService.class);
        trainings = mock(TrainingService.class);
        types = mock(TrainingTypeService.class);
        authentication = mock(AuthenticationService.class);
        gym = new GymFacade(users, trainees, trainers, trainings, types, authentication);
    }

    @Test
    void shouldDelegateTraineeOperations() {
        Trainee trainee = mock(Trainee.class);
        LocalDate dateOfBirth = LocalDate.of(2000, 1, 1);
        User user = mock(User.class);

        when(trainee.getUser()).thenReturn(user);
        when(user.getUsername()).thenReturn("Felipe.Gomez");
        when(trainees.create("Felipe", "Gomez", dateOfBirth, "Armenia")).thenReturn(trainee);
        when(trainees.findById(id)).thenReturn(trainee);
        when(trainees.findByUsername("Felipe.Gomez")).thenReturn(trainee);
        when(trainees.findAll()).thenReturn(List.of(trainee));
        when(trainees.update(id, "Felipe", "Lopez", dateOfBirth, "Calarca", false)).thenReturn(trainee);

        assertSame(trainee, gym.createTrainee("Felipe", "Gomez", dateOfBirth, "Armenia"));
        assertSame(trainee, gym.findTraineeById(id));
        assertSame(trainee, gym.findTraineeByUsername("Felipe.Gomez"));
        assertEquals(List.of(trainee), gym.findAllTrainees());
        assertSame(trainee, gym.updateTrainee(id, "Felipe", "Lopez", dateOfBirth, "Calarca", false));
        gym.deleteTrainee("Felipe.Gomez");
        verify(trainees).delete("Felipe.Gomez");
    }

    @Test
    void shouldDelegateTrainerOperations() {
        Trainer trainer = mock(Trainer.class);

        when(trainers.create("Ana", "Gomez", typeId)).thenReturn(trainer);
        when(trainers.findById(id)).thenReturn(trainer);
        when(trainers.findByUsername("Ana.Gomez")).thenReturn(trainer);
        when(trainers.findAll()).thenReturn(List.of(trainer));
        when(trainers.update(id, "Ana", "Lopez", false, typeId)).thenReturn(trainer);

        assertSame(trainer, gym.createTrainer("Ana", "Gomez", typeId));
        assertSame(trainer, gym.findTrainerById(id));
        assertSame(trainer, gym.findTrainerByUsername("Ana.Gomez"));
        assertEquals(List.of(trainer), gym.findAllTrainers());
        assertSame(trainer, gym.updateTrainer(id, "Ana", "Lopez", false, typeId));
    }

    @Test
    void shouldDelegateTrainingOperations() {
        Training training = mock(Training.class);
        LocalDateTime date = LocalDateTime.of(2026, 12, 10, 9, 30);

        when(trainings.create(id, otherId, "Fitness session", typeId, date, 60)).thenReturn(training);
        when(trainings.findById(id)).thenReturn(training);
        when(trainings.findAll()).thenReturn(List.of(training));

        assertSame(training, gym.createTraining(id, otherId, "Fitness session", typeId, date, 60));
        assertSame(training, gym.findTrainingById(id));
        assertEquals(List.of(training), gym.findAllTrainings());
    }

    @Test
    void shouldDelegateTrainingTypeOperations() {
        TrainingType type = mock(TrainingType.class);

        when(types.findById(typeId)).thenReturn(type);
        when(types.findByName("Fitness")).thenReturn(type);
        when(types.findAll()).thenReturn(List.of(type));

        assertSame(type, gym.findTrainingTypeById(typeId));
        assertSame(type, gym.findTrainingTypeByName("Fitness"));
        assertEquals(List.of(type), gym.findAllTrainingTypes());
    }

    @Test
    void shouldDelegateAuthenticationOperations() {
        when(authentication.login("Felipe.Gomez", "Abc1234567")).thenReturn(true);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getLoggedInUsername()).thenReturn("Felipe.Gomez");

        assertTrue(gym.login("Felipe.Gomez", "Abc1234567"));
        assertTrue(gym.isAuthenticated());
        assertEquals("Felipe.Gomez", gym.getLoggedInUsername());

        gym.logout();
        verify(authentication).logout();
    }

    @Test
    void shouldAllowPublicOperationsWithoutAuthentication() {
        gym.createTrainee("Felipe", "Gomez", null, null);
        gym.createTrainer("Ana", "Gomez", typeId);

        verify(trainees).create("Felipe", "Gomez", null, null);
        verify(trainers).create("Ana", "Gomez", typeId);

        verify(authentication, never()).requireAuthentication();
    }

    @Test
    void shouldRequireAuthenticationForTraineeOperations() {
        doThrow(new SecurityException("Authentication required")).when(authentication).requireAuthentication();

        assertAll(
                () -> assertThrows(SecurityException.class, () -> gym.findTraineeById(id)),
                () -> assertThrows(SecurityException.class, () -> gym.findTraineeByUsername("Felipe.Gomez")),
                () -> assertThrows(SecurityException.class, () -> gym.findAllTrainees()),
                () -> assertThrows(SecurityException.class, () -> gym.updateTrainee(id, "Felipe", "Gomez", null, null, true)),
                () -> assertThrows(SecurityException.class, () -> gym.deleteTrainee("Felipe.Gomez"))
        );
        verifyNoInteractions(trainees);
    }

    @Test
    void shouldRequireAuthenticationForTrainerOperations() {
        doThrow(new SecurityException("Authentication required")).when(authentication).requireAuthentication();

        assertAll(
                () -> assertThrows(SecurityException.class, () -> gym.findTrainerById(id)),
                () -> assertThrows(SecurityException.class, () -> gym.findTrainerByUsername("Ana.Gomez")),
                () -> assertThrows(SecurityException.class, () -> gym.findAllTrainers()),
                () -> assertThrows(SecurityException.class, () -> gym.updateTrainer(id, "Ana", "Gomez", true, typeId))
        );
        verifyNoInteractions(trainers);
    }

    @Test
    void shouldRequireAuthenticationForTrainingOperations() {
        doThrow(new SecurityException("Authentication required"))
                .when(authentication).requireAuthentication();

        assertAll(
                () -> assertThrows(SecurityException.class, () -> gym.findTrainingById(id)),
                () -> assertThrows(SecurityException.class, () -> gym.findAllTrainings()),
                () -> assertThrows(SecurityException.class, () -> gym.createTraining(id, otherId, "Fitness session", typeId, LocalDateTime.now(), 60)),
                () -> assertThrows(SecurityException.class, () -> gym.findTraineeTrainings("Felipito.Perez", null, null, null, null)),
                () -> assertThrows(SecurityException.class, () -> gym.findTrainerTrainings("Fulanito.Garcia", null, null, null))
        );

        verifyNoInteractions(trainings);
    }

    @Test
    void shouldDelegateTrainingCriteriaOperations() {
        LocalDate fromDate = LocalDate.of(2026, 11, 25);
        LocalDate toDate = LocalDate.of(2026, 11, 30);
        Training training = mock(Training.class);

        when(trainings.findTraineeTrainings("Felipito.Perez", fromDate, toDate, "Garcia", "Fitness")).thenReturn(List.of(training));
        when(trainings.findTrainerTrainings("Fulanito.Garcia", fromDate, toDate, "Felipito")).thenReturn(List.of(training));

        assertEquals(List.of(training), gym.findTraineeTrainings("Felipito.Perez", fromDate, toDate, "Garcia", "Fitness"));
        assertEquals(List.of(training), gym.findTrainerTrainings("Fulanito.Garcia", fromDate, toDate, "Felipito"));
        verify(authentication, times(2)).requireAuthentication();
    }
}
