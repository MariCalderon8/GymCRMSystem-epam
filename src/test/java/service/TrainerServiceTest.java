package service;

import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.dao.impl.TraineeDaoImpl;
import com.epam.training.gym.dao.impl.TrainerDaoImpl;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.TrainingType;

import com.epam.training.gym.model.User;
import com.epam.training.gym.service.TrainerService;
import com.epam.training.gym.service.TrainingTypeService;
import com.epam.training.gym.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TrainerServiceTest {

    private TrainerDao trainerDao;
    private UserService userService;
    private TrainingTypeService trainingTypeService;
    private TrainerService service;
    private UUID id;
    private UUID typeId;
    private TrainingType specialization;
    private Trainer trainer;

    @BeforeEach
    void setUp() {
        trainerDao = mock(TrainerDao.class);
        userService = mock(UserService.class);
        trainingTypeService = mock(TrainingTypeService.class);
        service = new TrainerService();
        service.setTrainerDao(trainerDao);
        service.setUserService(userService);
        service.setTrainingTypeService(trainingTypeService);
        id = UUID.randomUUID();
        typeId = UUID.randomUUID();
        specialization = mock(TrainingType.class);
        when(specialization.getId()).thenReturn(typeId);
        trainer = new Trainer(new User("Ana", "Gomez", "Ana.Gomez", "Abc1234567"), specialization);
    }

    @Test
    void shouldCreateTrainer() {
        when(trainingTypeService.findById(typeId)).thenReturn(specialization);
        when(userService.generateUsername("Ana", "Gomez")).thenReturn("Ana.Gomez");
        when(userService.generatePassword()).thenReturn("Abc1234567");
        when(trainerDao.create(any(Trainer.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Trainer result = service.create("Ana", "Gomez", typeId);
        assertAll(
                () -> assertEquals("Ana", result.getUser().getFirstName()),
                () -> assertEquals("Gomez", result.getUser().getLastName()),
                () -> assertEquals("Ana.Gomez", result.getUser().getUsername()),
                () -> assertEquals("Abc1234567", result.getUser().getPassword()),
                () -> assertTrue(result.getUser().isActive()),
                () -> assertSame(specialization, result.getSpecialization()));
        verify(trainerDao).create(same(result));
    }

    @Test
    void shouldRejectCreationWithMissingSpecialization() {
        when(trainingTypeService.findById(typeId)).thenThrow(new NoSuchElementException());
        assertThrows(NoSuchElementException.class, () -> service.create("Ana", "Gomez", typeId));
        verify(trainerDao, never()).create(any(Trainer.class));
    }

    @Test
    void shouldFindTrainerById() {
        when(trainerDao.findById(id)).thenReturn(Optional.of(trainer));
        assertSame(trainer, service.findById(id));
    }

    @Test
    void shouldRejectMissingTrainerById() {
        when(trainerDao.findById(id)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.findById(id));
    }

    @Test
    void shouldFindTrainerByUsername() {
        when(trainerDao.findByUsername("Ana.Gomez")).thenReturn(Optional.of(trainer));
        assertSame(trainer, service.findByUsername("Ana.Gomez"));
    }

    @Test
    void shouldRejectMissingTrainerByUsername() {
        when(trainerDao.findByUsername("missing")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.findByUsername("missing"));
    }

    @Test
    void shouldFindAllTrainers() {
        when(trainerDao.findAll()).thenReturn(List.of(trainer));
        assertEquals(List.of(trainer), service.findAll());
    }

    @Test
    void shouldUpdateTrainerWithoutChangingCredentials() {
        UUID newTypeId = UUID.randomUUID();
        TrainingType newType = mock(TrainingType.class);
        when(newType.getId()).thenReturn(newTypeId);
        when(trainerDao.findById(id)).thenReturn(Optional.of(trainer));
        when(trainingTypeService.findById(newTypeId)).thenReturn(newType);
        Trainer result = service.update(id, "Ana Maria", "Lopez", false, newTypeId);
        assertSame(trainer, result);
        assertAll(
                () -> assertEquals("Ana Maria", result.getUser().getFirstName()),
                () -> assertEquals("Lopez", result.getUser().getLastName()),
                () -> assertFalse(result.getUser().isActive()),
                () -> assertSame(newType, result.getSpecialization()),
                () -> assertEquals("Ana.Gomez", result.getUser().getUsername()),
                () -> assertEquals("Abc1234567", result.getUser().getPassword()));
        verify(trainerDao, never()).create(any(Trainer.class));
    }

    @Test
    void shouldRejectUpdateOfMissingTrainer() {
        when(trainerDao.findById(id)).thenReturn(Optional.empty());
        // Also allow implementations that validate the specialization first.
        when(trainingTypeService.findById(typeId)).thenReturn(specialization);
        assertThrows(NoSuchElementException.class,
                () -> service.update(id, "Ana", "Gomez", true, typeId));
    }
}