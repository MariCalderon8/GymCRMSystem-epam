package service;

import com.epam.training.gym.dao.UserDao;
import com.epam.training.gym.model.User;
import com.epam.training.gym.service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AutheticationServiceTest {

    private AuthenticationService service;
    private UserDao userDao;
    private User user;

    @BeforeEach
    void setUp() {
        userDao = mock(UserDao.class);
        service = new AuthenticationService();
        service.setUserDao(userDao);

        user = new User("Felipe", "Gomez", "Felipe.Gomez", "Abc1234567");
    }

    @Test
    void shouldStartWithoutAuthenticatedUser() {
        assertFalse(service.isAuthenticated());
        assertNull(service.getLoggedInUsername());
    }

    @Test
    void shouldLoginWithValidCredentials() {
        when(userDao.findByUsername("Felipe.Gomez")).thenReturn(Optional.of(user));

        assertTrue(service.login("Felipe.Gomez", "Abc1234567"));
        assertTrue(service.isAuthenticated());
        assertEquals("Felipe.Gomez", service.getLoggedInUsername());
    }

    @Test
    void shouldRejectInvalidPassword() {
        when(userDao.findByUsername("Felipe.Gomez")).thenReturn(Optional.of(user));

        assertFalse(service.login("Felipe.Gomez", "wrongPassword"));
        assertFalse(service.isAuthenticated());
        assertNull(service.getLoggedInUsername());
    }

    @Test
    void shouldRejectUnknownUsername() {
        when(userDao.findByUsername("unknown")).thenReturn(Optional.empty());
        assertFalse(service.login("unknown", "Abc1234567"));
        assertFalse(service.isAuthenticated());
        assertNull(service.getLoggedInUsername());
    }

    @Test
    void shouldRejectInvalidUsername() {
        assertFalse(service.login(null, "Abc1234567"));
        assertFalse(service.login("", "Abc1234567"));
        assertFalse(service.login("   ", "Abc1234567"));
        assertFalse(service.isAuthenticated());
    }

    @Test
    void shouldRejectInvalidPasswordInput() {
        assertFalse(service.login("Felipe.Gomez", null));
        assertFalse(service.login("Felipe.Gomez", ""));
        assertFalse(service.login("Felipe.Gomez", "   "));
        assertFalse(service.isAuthenticated());
    }

    @Test
    void shouldLogoutAuthenticatedUser() {
        loginSuccessfully();

        service.logout();

        assertFalse(service.isAuthenticated());
        assertNull(service.getLoggedInUsername());
    }

    @Test
    void shouldRejectUnauthenticatedOperation() {
        assertThrows(SecurityException.class, () -> service.requireAuthentication());
    }

    @Test
    void shouldAllowAuthenticatedOperation() {
        loginSuccessfully();
        assertDoesNotThrow(() -> service.requireAuthentication());
    }

    @Test
    void shouldReplaceSessionAfterNewSuccessfulLogin() {
        loginSuccessfully();
        User anotherUser = new User("Ana", "Lopez", "Ana.Lopez", "Xyz1234567");

        when(userDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(anotherUser));

        assertTrue(service.login("Ana.Lopez", "Xyz1234567"));
        assertTrue(service.isAuthenticated());
        assertEquals("Ana.Lopez", service.getLoggedInUsername());
    }

    private void loginSuccessfully() {
        when(userDao.findByUsername("Felipe.Gomez")).thenReturn(Optional.of(user));
        assertTrue(service.login("Felipe.Gomez", "Abc1234567"));
    }
}
