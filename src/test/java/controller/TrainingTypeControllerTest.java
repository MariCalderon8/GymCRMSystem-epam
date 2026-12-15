package controller;

import com.epam.training.gym.controller.TrainingTypeController;
import com.epam.training.gym.exception.GlobalExceptionHandler;
import com.epam.training.gym.facade.GymFacade;
import com.epam.training.gym.mapper.TrainingTypeMapper;
import com.epam.training.gym.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

class TrainingTypeControllerTest {
    private static final String URL = "/api/v1/training-types";
    private final JsonMapper json = JsonMapper.builder().build();
    private GymFacade gym;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        gym = mock(GymFacade.class);
        mvc = MockMvcBuilders.standaloneSetup(new TrainingTypeController(gym, new TrainingTypeMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldGetTrainingTypes() throws Exception {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        TrainingType type = mock(TrainingType.class);
        when(type.getId()).thenReturn(id);
        when(type.getName()).thenReturn("Fitness");
        when(gym.findAllTrainingTypes()).thenReturn(List.of(type));
        var response = mvc.perform(get(URL)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        var body = json.readTree(response.getContentAsString());
        assertEquals(1, body.size());
        assertEquals(id.toString(), body.get(0).get("trainingTypeId").asString());
        assertEquals("Fitness", body.get(0).get("trainingType").asString());
    }

    @Test
    void shouldReturnEmptyList() throws Exception {
        when(gym.findAllTrainingTypes()).thenReturn(List.of());
        var response = mvc.perform(get(URL)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        assertEquals(0, json.readTree(response.getContentAsString()).size());
    }

    @Test
    void shouldHandleUnexpectedError() throws Exception {
        when(gym.findAllTrainingTypes()).thenThrow(new RuntimeException("Internal failure"));
        var response = mvc.perform(get(URL)).andReturn().getResponse();
        assertEquals(500, response.getStatus());
        assertEquals("An unexpected error occurred", json.readTree(response.getContentAsString()).get("detail").asString());
    }
}
