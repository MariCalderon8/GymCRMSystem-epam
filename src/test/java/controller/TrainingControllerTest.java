package controller;

import com.epam.training.gym.controller.TrainingController;
import com.epam.training.gym.exception.GlobalExceptionHandler;
import com.epam.training.gym.facade.GymFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

class TrainingControllerTest {
    private static final String URL = "/api/v1/trainings";
    private static final String BODY = """
            {"traineeUsername":"Lucas.Smith","trainerUsername":"Ana.Jones","trainingName":"Morning session","trainingDate":"2026-12-14","trainingDuration":60}
            """;
    private GymFacade gym;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        gym = mock(GymFacade.class);
        mvc = MockMvcBuilders.standaloneSetup(new TrainingController(gym))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldCreateTraining() throws Exception {
        var response = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        assertTrue(response.getContentAsString().isEmpty());
        verify(gym).createTraining("Lucas.Smith", "Ana.Jones", "Morning session", LocalDateTime.of(2026, 12, 14, 0, 0), 60);
    }

    @Test
    void shouldRejectInvalidDuration() throws Exception {
        var response = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY.replace("60", "0"))).andReturn().getResponse();
        assertEquals(400, response.getStatus());
        verifyNoInteractions(gym);
    }

    @Test
    void shouldRejectMissingParticipant() throws Exception {
        var response = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY.replace("Ana.Jones", ""))).andReturn().getResponse();
        assertEquals(400, response.getStatus());
        verifyNoInteractions(gym);
    }

    @Test
    void shouldReturnNotFoundForUnknownParticipant() throws Exception {
        when(gym.createTraining("Lucas.Smith", "Ana.Jones", "Morning session", LocalDateTime.of(2026, 12, 14, 0, 0), 60))
                .thenThrow(new NoSuchElementException("Trainer not found"));
        var response = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY)).andReturn().getResponse();
        assertEquals(404, response.getStatus());
    }
}
