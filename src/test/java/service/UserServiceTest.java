package service;

import com.epam.training.gym.dao.impl.TraineeDaoImpl;
import com.epam.training.gym.dao.impl.TrainerDaoImpl;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.TrainingType;
import com.epam.training.gym.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {

    private UserService userService;
    private TraineeDaoImpl traineeDao;
    private TrainerDaoImpl trainerDao;

    @BeforeEach
    void setUp() {
        traineeDao = new TraineeDaoImpl();
        traineeDao.setStorage(new HashMap<>());

        trainerDao = new TrainerDaoImpl();
        trainerDao.setStorage(new HashMap<>());

        userService = new UserService();
        userService.setTraineeDao(traineeDao);
        userService.setTrainerDao(trainerDao);
    }


    @Test
    void shouldGeneratePasswordWithTenCharacters() {
        String password = userService.generatePassword();

        assertNotNull(password);
        assertEquals(10, password.length());
    }

    @Test
    void shouldGenerateAlphanumericPassword() {
        String password = userService.generatePassword();

        assertTrue(password.matches("[A-Za-z0-9]{10}"));
    }

    @Test
    void shouldRejectEmptyFirstName() {
        assertThrows(IllegalArgumentException.class, () -> userService.validateNames("", "Gomez"));
    }

    @Test
    void shouldRejectEmptyLastName() {
        assertThrows(IllegalArgumentException.class, () -> userService.validateNames("Felipe", ""));
    }

    @Test
    void shouldGenerateUsernameWithoutSuffix() {
        String username = userService.generateUsername("Felipe", "Gomez");
        assertEquals("Felipe.Gomez", username);
    }

    @Test
    void shouldGenerateUsernameWithSuffix() {
        Trainer trainer = new Trainer(
                UUID.randomUUID(),
                "Felipe",
                "Gomez",
                "Felipe.Gomez",
                "Abc1234567",
                true,
                new TrainingType(UUID.randomUUID(), "Fitness")
        );
        Trainee trainee = new Trainee(
                UUID.randomUUID(),
                "Felipe",
                "Gomez",
                "Felipe.Gomez1",
                "Abc1234567",
                true,
                null,
                null
        );

        trainerDao.create(trainer);
        traineeDao.create(trainee);

        String username = userService.generateUsername("Felipe", "Gomez");
        assertEquals("Felipe.Gomez2", username);
    }
}
