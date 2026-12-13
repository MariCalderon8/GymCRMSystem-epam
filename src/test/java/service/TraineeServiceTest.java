package service;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.User;
import com.epam.training.gym.service.TraineeService;
import com.epam.training.gym.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TraineeServiceTest {

    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private UserService userService;
    private TraineeService service;
    private UUID id;
    private Trainee trainee;

    @BeforeEach
    void setUp() {
        traineeDao = mock(TraineeDao.class);
        trainerDao = mock(TrainerDao.class);
        userService = mock(UserService.class);
        service = new TraineeService();
        service.setTraineeDao(traineeDao);
        service.setTrainerDao(trainerDao);
        service.setUserService(userService);
        id = UUID.randomUUID();
        trainee = new Trainee(new User("Felipe", "Gomez", "Felipe.Gomez", "Abc1234567"), LocalDate.of(2000, 1, 1), "Armenia");
    }

    @Test
    void shouldCreateTrainee() {
        when(userService.generateUsername("Felipe", "Gomez")).thenReturn("Felipe.Gomez");
        when(userService.generatePassword()).thenReturn("Abc1234567");
        when(traineeDao.create(any(Trainee.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Trainee result = service.create("Felipe", "Gomez", LocalDate.of(2000, 1, 1), "Armenia");
        assertAll(
                () -> assertEquals("Felipe", result.getUser().getFirstName()),
                () -> assertEquals("Gomez", result.getUser().getLastName()),
                () -> assertEquals("Felipe.Gomez", result.getUser().getUsername()),
                () -> assertEquals("Abc1234567", result.getUser().getPassword()),
                () -> assertTrue(result.getUser().isActive()),
                () -> assertEquals(LocalDate.of(2000, 1, 1), result.getDateOfBirth()),
                () -> assertEquals("Armenia", result.getAddress()));
        verify(traineeDao).create(same(result));
    }

    @Test
    void shouldFindTraineeById() {
        when(traineeDao.findById(id)).thenReturn(Optional.of(trainee));
        assertSame(trainee, service.findById(id));
    }

    @Test
    void shouldRejectMissingTraineeById() {
        when(traineeDao.findById(id)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.findById(id));
    }

    @Test
    void shouldFindTraineeByUsername() {
        when(traineeDao.findByUsername("Felipe.Gomez")).thenReturn(Optional.of(trainee));
        assertSame(trainee, service.findByUsername("Felipe.Gomez"));
    }

    @Test
    void shouldRejectMissingTraineeByUsername() {
        when(traineeDao.findByUsername("missing")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.findByUsername("missing"));
    }

    @Test
    void shouldFindAllTrainees() {
        when(traineeDao.findAll()).thenReturn(List.of(trainee));
        assertEquals(List.of(trainee), service.findAll());
    }

    @Test
    void shouldUpdateExistingTraineeWithoutChangingCredentials() {
        when(traineeDao.findById(id)).thenReturn(Optional.of(trainee));
        LocalDate birthDate = LocalDate.of(1999, 2, 1);
        Trainee result = service.update(id, "Felipe Andres", "Lopez", birthDate, "Calarca", false);
        assertSame(trainee, result);
        assertAll(
                () -> assertEquals("Felipe Andres", result.getUser().getFirstName()),
                () -> assertEquals("Lopez", result.getUser().getLastName()),
                () -> assertFalse(result.getUser().isActive()),
                () -> assertEquals(birthDate, result.getDateOfBirth()),
                () -> assertEquals("Calarca", result.getAddress()),
                () -> assertEquals("Felipe.Gomez", result.getUser().getUsername()),
                () -> assertEquals("Abc1234567", result.getUser().getPassword()));
        verify(traineeDao, never()).create(any(Trainee.class));
    }

    @Test
    void shouldRejectUpdateOfMissingTrainee() {
        when(traineeDao.findById(id)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> service.update(id, "Felipe", "Gomez", null, null, true));
    }

    @Test
    void shouldDeleteTrainee() {
        when(traineeDao.deleteByUsername("Felipe.Gomez")).thenReturn(true);
        service.delete("Felipe.Gomez");
        verify(traineeDao).deleteByUsername("Felipe.Gomez");
    }

    @Test
    void shouldRejectDeletionOfMissingTrainee() {
        when(traineeDao.deleteByUsername("unknown")).thenReturn(false);
        assertThrows(NoSuchElementException.class, () -> service.delete("unknown"));
    }

    @Test
    void shouldFindUnassignedTrainers() {
        Trainee trainee = mock(Trainee.class);
        Trainer trainer = mock(Trainer.class);

        when(trainee.getId()).thenReturn(id);
        when(traineeDao.findByUsername("Felipe.Gomez")).thenReturn(Optional.of(trainee));
        when(trainerDao.findUnassignedByTraineeId(id)).thenReturn(List.of(trainer));

        assertEquals(List.of(trainer), service.findUnassignedTrainers("Felipe.Gomez"));
    }

    @Test
    void shouldRejectUnassignedTrainersOfMissingTrainee() {
        when(traineeDao.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> service.findUnassignedTrainers("unknown")
        );

        verifyNoInteractions(trainerDao);
    }

    @Test
    void shouldAssignTrainersToTrainee() {
        Trainer trainer = mock(Trainer.class);

        when(trainer.getId()).thenReturn(UUID.randomUUID());
        when(traineeDao.findByUsername("Felipe.Gomez")).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsername("Ana.Gomez")).thenReturn(Optional.of(trainer));
        List<Trainer> result = service.updateTrainers("Felipe.Gomez", List.of("Ana.Gomez"));

        assertEquals(List.of(trainer), result);
        assertEquals(List.of(trainer), trainee.getTrainers());
    }
}