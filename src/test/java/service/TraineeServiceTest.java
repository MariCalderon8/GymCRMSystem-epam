package service;

import com.epam.training.gym.dao.impl.TraineeDaoImpl;
import com.epam.training.gym.dao.impl.TrainerDaoImpl;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.service.TraineeService;
import com.epam.training.gym.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class TraineeServiceTest {

    private TraineeService traineeService;
    private Map<UUID, Trainee> storage;
    private Trainee trainee;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();

        TraineeDaoImpl traineeDao = new TraineeDaoImpl();
        traineeDao.setStorage(storage);

        TrainerDaoImpl trainerDao = new TrainerDaoImpl();
        trainerDao.setStorage(new HashMap<>());

        UserService userService = new UserService();
        userService.setTraineeDao(traineeDao);
        userService.setTrainerDao(trainerDao);

        traineeService = new TraineeService();
        traineeService.setTraineeDao(traineeDao);
        traineeService.setUserService(userService);

        trainee = new Trainee(
                UUID.randomUUID(),
                "Felipe",
                "Gomez",
                "Felipe.Gomez",
                "Abc1234567",
                true,
                LocalDate.of(2000, 5, 15),
                "Armenia"
        );

        storage.put(trainee.getUserId(), trainee);
    }

    @Test
    void shouldCreateTrainee() {

        Trainee result = traineeService.create(
                "Maria",
                "Lopez",
                LocalDate.of(2001, 3, 10),
                "Bogota"
        );

        assertNotNull(result.getUserId());
        assertEquals("Maria.Lopez", result.getUsername());
        assertEquals(10, result.getPassword().length());
        assertEquals("Maria", result.getFirstName());
        assertEquals("Lopez", result.getLastName());
        assertEquals(LocalDate.of(2001, 3, 10), result.getDateOfBirth());
        assertEquals("Bogota", result.getAddress());
        assertTrue(result.isActive());
        assertSame(result, storage.get(result.getUserId()));
    }

    @Test
    void shouldFindTraineeById() {
        assertSame(trainee, traineeService.findById(trainee.getUserId()));
    }

    @Test
    void shouldFindTraineeByUsername() {
        assertSame(trainee, traineeService.findByUsername("Felipe.Gomez"));
    }

    @Test
    void shouldFindAllTrainees() {
        var result = traineeService.findAll();

        assertEquals(1, result.size());
        assertTrue(result.contains(trainee));
    }

    @Test
    void shouldUpdateTrainee() {

        Trainee result = traineeService.update(
                trainee.getUserId(),
                "Carlos",
                "Perez",
                LocalDate.of(2002, 6, 15),
                "Medellin",
                false
        );

        assertEquals(trainee.getUserId(), result.getUserId());
        assertEquals(trainee.getUsername(), result.getUsername());
        assertEquals(trainee.getPassword(), result.getPassword());

        assertEquals("Carlos", result.getFirstName());
        assertEquals("Perez", result.getLastName());
        assertEquals(LocalDate.of(2002, 6, 15), result.getDateOfBirth());
        assertEquals("Medellin", result.getAddress());
        assertFalse(result.isActive());

        assertSame(result, storage.get(trainee.getUserId()));
        assertEquals(1, storage.size());
    }

    @Test
    void shouldDeleteTrainee() {
        traineeService.delete(trainee.getUserId());
        assertTrue(storage.isEmpty());
    }

    @Test
    void shouldRejectNonexistentTrainee() {
        UUID id = UUID.randomUUID();
        assertAll(
                () -> assertThrows(NoSuchElementException.class, () -> traineeService.findById(id)),
                () -> assertThrows(NoSuchElementException.class, () -> traineeService.findByUsername("Unknown.User")),
                () -> assertThrows(NoSuchElementException.class, () -> traineeService.delete(id))
        );

        assertEquals(1, storage.size());
    }
}