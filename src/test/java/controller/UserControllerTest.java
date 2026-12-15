package controller;

import com.epam.training.gym.controller.UserController;
import com.epam.training.gym.exception.GlobalExceptionHandler;
import com.epam.training.gym.facade.GymFacade;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

class UserControllerTest {

    private static final String URL = "/api/v1/users";
    private static final String USERNAME = "Lucas.Smith";

    private GymFacade gym;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        gym = mock(GymFacade.class);
        mvc = MockMvcBuilders.standaloneSetup(new UserController(gym))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldChangePassword() throws Exception {
        var response = mvc.perform(put(URL + "/{username}/password", USERNAME)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"oldPassword":"Password123","newPassword":"Password456"}
                        """)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        assertTrue(response.getContentAsString().isEmpty());
        verify(gym).changePassword(USERNAME, "Password123", "Password456");
    }

    @Test
    void shouldRejectMissingOldPassword() throws Exception {
        var response = mvc.perform(put(URL + "/{username}/password", USERNAME)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"newPassword":"Password456"}
                        """)).andReturn().getResponse();

        assertEquals(400, response.getStatus());
        verifyNoInteractions(gym);
    }

    @Test
    void shouldRejectMissingNewPassword() throws Exception {
        var response = mvc.perform(put(URL + "/{username}/password", USERNAME)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"oldPassword":"Password123"}
                        """)).andReturn().getResponse();

        assertEquals(400, response.getStatus());
        verifyNoInteractions(gym);
    }

    @Test
    void shouldRejectShortNewPassword() throws Exception {
        var response = mvc.perform(put(URL + "/{username}/password", USERNAME)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"oldPassword":"Password123","newPassword":"Short123"}
                        """)).andReturn().getResponse();

        assertEquals(400, response.getStatus());
        verifyNoInteractions(gym);
    }

    @Test
    void shouldRejectIncorrectOldPassword() throws Exception {
        doThrow(new IllegalArgumentException("Incorrect current password"))
                .when(gym).changePassword(USERNAME, "WrongPassword", "Password456");

        var response = mvc.perform(put(URL + "/{username}/password", USERNAME)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"oldPassword":"WrongPassword","newPassword":"Password456"}
                        """)).andReturn().getResponse();

        assertEquals(400, response.getStatus());
        verify(gym).changePassword(USERNAME, "WrongPassword", "Password456");
    }

    @Test
    void shouldRejectSamePassword() throws Exception {
        doThrow(new IllegalArgumentException("New password must be different"))
                .when(gym).changePassword(USERNAME, "Password123", "Password123");

        var response = mvc.perform(put(URL + "/{username}/password", USERNAME)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"oldPassword":"Password123","newPassword":"Password123"}
                        """))
                .andReturn().getResponse();

        assertEquals(400, response.getStatus());
        verify(gym).changePassword(USERNAME, "Password123", "Password123");
    }

    @Test
    void shouldReturnNotFound() throws Exception {
        doThrow(new NoSuchElementException("User not found"))
                .when(gym).changePassword(USERNAME, "Password123", "Password456");

        var response = mvc.perform(put(URL + "/{username}/password", USERNAME)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"oldPassword":"Password123","newPassword":"Password456"}
                        """))
                .andReturn().getResponse();

        assertEquals(404, response.getStatus());
    }

    @Test
    void shouldRejectUnauthenticatedUser() throws Exception {
        doThrow(new SecurityException("Authentication required"))
                .when(gym).changePassword(USERNAME, "Password123", "Password456");

        var response = mvc.perform(put(URL + "/{username}/password", USERNAME)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"oldPassword":"Password123","newPassword":"Password456"}
                        """))
                .andReturn().getResponse();

        assertEquals(401, response.getStatus());
        assertNotNull(response.getHeader("WWW-Authenticate"));
    }
}