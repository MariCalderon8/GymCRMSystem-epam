package service;

import com.epam.training.gym.dao.UserDao;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.TrainingType;
import com.epam.training.gym.model.User;
import com.epam.training.gym.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserServiceTest {

    private UserService userService;
    private UserDao userDao;

    @BeforeEach
    void setUp() {
        userDao = mock(UserDao.class);

        userService = new UserService();
        userService.setUserDao(userDao);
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
        when(userDao.findByUsername("Felipe.Gomez")).thenReturn(Optional.empty());
        String username = userService.generateUsername("Felipe", "Gomez");

        assertEquals("Felipe.Gomez", username);
    }

    @Test
    void shouldGenerateUsernameWithSuffix() {
        User firstUser = new User("Felipe", "Gomez", "Felipe.Gomez", "Abc1234567");
        User secondUser = new User("Felipe", "Gomez", "Felipe.Gomez1", "Abc1234567");

        when(userDao.findByUsername("Felipe.Gomez")).thenReturn(Optional.of(firstUser));
        when(userDao.findByUsername("Felipe.Gomez1")).thenReturn(Optional.of(secondUser));
        when(userDao.findByUsername("Felipe.Gomez2")).thenReturn(Optional.empty());

        String username = userService.generateUsername("Felipe", "Gomez");
        assertEquals("Felipe.Gomez2", username);
    }

    @Test
    void shouldChangePassword() {
        User user = new User("Felipe", "Gomez", "Felipe.Gomez", "Abc1234567");

        when(userDao.findByUsername("Felipe.Gomez")).thenReturn(Optional.of(user));
        userService.changePassword("Felipe.Gomez", "Abc1234567", "Xyz1234567");

        assertEquals("Xyz1234567", user.getPassword());
        assertEquals("Felipe.Gomez", user.getUsername());
    }

    @Test
    void shouldRejectPasswordChangeOfMissingUser() {
        when(userDao.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> userService.changePassword("unknown", "Abc1234567", "Xyz1234567")
        );
    }

    @Test
    void shouldActivateUser() {
        User user = new User("Felipe", "Gomez",
                "Felipe.Gomez", "Abc1234567");

        user.setActive(false);

        when(userDao.findByUsername("Felipe.Gomez"))
                .thenReturn(Optional.of(user));

        userService.changeActiveStatus("Felipe.Gomez", true);

        assertTrue(user.isActive());
    }

    @Test
    void shouldDeactivateUser() {
        User user = new User("Felipe", "Gomez",
                "Felipe.Gomez", "Abc1234567");

        when(userDao.findByUsername("Felipe.Gomez"))
                .thenReturn(Optional.of(user));

        userService.changeActiveStatus("Felipe.Gomez", false);

        assertFalse(user.isActive());
    }

    @Test
    void shouldRejectActivationOfAlreadyActiveUser() {
        User user = new User("Felipe", "Gomez",
                "Felipe.Gomez", "Abc1234567");

        when(userDao.findByUsername("Felipe.Gomez"))
                .thenReturn(Optional.of(user));

        assertThrows(IllegalStateException.class,
                () -> userService.changeActiveStatus("Felipe.Gomez", true));

        assertTrue(user.isActive());
    }

    @Test
    void shouldRejectDeactivationOfAlreadyInactiveUser() {
        User user = new User("Felipe", "Gomez",
                "Felipe.Gomez", "Abc1234567");

        user.setActive(false);

        when(userDao.findByUsername("Felipe.Gomez"))
                .thenReturn(Optional.of(user));

        assertThrows(IllegalStateException.class,
                () -> userService.changeActiveStatus("Felipe.Gomez", false));

        assertFalse(user.isActive());
    }

    @Test
    void shouldRejectStatusChangeOfMissingUser() {
        when(userDao.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> userService.changeActiveStatus("unknown", true));
    }
}
