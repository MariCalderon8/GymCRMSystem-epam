package dao;

import com.epam.training.gym.dao.UserDao;
import com.epam.training.gym.model.User;
import config.PersistenceTestTC;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserDaoTest extends PersistenceTestTC {

    private UserDao userDao;
    private User user;

    @BeforeEach
    void setUp() {
        userDao = context.getBean(UserDao.class);
        user = new User("Felipe", "Gomez", "Felipe.Gomez", "Abc1234567");
        entityManager.persist(user);
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void shouldFindUserByUsername() {
        User result = userDao.findByUsername("Felipe.Gomez").orElseThrow();

        assertAll(
                () -> assertEquals(user.getId(), result.getId()),
                () -> assertEquals("Felipe", result.getFirstName()),
                () -> assertEquals("Gomez", result.getLastName()),
                () -> assertEquals("Felipe.Gomez", result.getUsername()),
                () -> assertEquals("Abc1234567", result.getPassword()),
                () -> assertTrue(result.isActive())
        );
    }

    @Test
    void shouldReturnEmptyWhenUsernameDoesNotExist() {
        assertTrue(userDao.findByUsername("unknown").isEmpty());
    }

    @Test
    void shouldPersistPasswordChange() {
        User existing = userDao.findByUsername("Felipe.Gomez").orElseThrow();
        existing.setPassword("Xyz1234567");
        entityManager.flush();
        entityManager.clear();

        User result = userDao.findByUsername("Felipe.Gomez").orElseThrow();

        assertEquals("Xyz1234567", result.getPassword());
    }

    @Test
    void shouldPersistActiveStatusChange() {
        User existing = userDao.findByUsername("Felipe.Gomez").orElseThrow();
        existing.setActive(false);
        entityManager.flush();
        entityManager.clear();

        User result = userDao.findByUsername("Felipe.Gomez").orElseThrow();

        assertFalse(result.isActive());
    }
}
