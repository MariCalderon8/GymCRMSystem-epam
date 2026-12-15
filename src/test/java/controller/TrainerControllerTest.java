package controller;

import com.epam.training.gym.controller.TrainerController;
import com.epam.training.gym.exception.GlobalExceptionHandler;
import com.epam.training.gym.facade.GymFacade;
import com.epam.training.gym.mapper.TrainerMapper;
import com.epam.training.gym.mapper.TrainingTypeMapper;
import com.epam.training.gym.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class TrainerControllerTest {
    private static final String URL = "/api/v1/trainers";
    private static final String USERNAME = "Ana.Jones";
    private static final UUID TYPE_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID TRAINER_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private final JsonMapper json = JsonMapper.builder().build();
    private GymFacade gym;
    private MockMvc mvc;
    private Trainer trainer;
    private Trainee trainee;
    private TrainingType type;

    @BeforeEach
    void setUp() {
        gym = mock(GymFacade.class);
        type = mock(TrainingType.class);
        when(type.getId()).thenReturn(TYPE_ID);
        when(type.getName()).thenReturn("Fitness");
        trainer = mock(Trainer.class);
        when(trainer.getId()).thenReturn(TRAINER_ID);
        when(trainer.getUser()).thenReturn(new User("Ana", "Jones", USERNAME, "Password456"));
        when(trainer.getSpecialization()).thenReturn(type);
        trainee = new Trainee(new User("Lucas", "Smith", "Lucas.Smith", "Password123"), LocalDate.of(2000, 5, 10), "Armenia");
        mvc = MockMvcBuilders.standaloneSetup(new TrainerController(gym, new TrainerMapper(new TrainingTypeMapper())))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldRegisterTrainer() throws Exception {
        when(gym.createTrainer("Ana", "Jones", TYPE_ID)).thenReturn(trainer);
        var response = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName":"Ana","lastName":"Jones","specialization":"%s"}
                """.formatted(TYPE_ID))).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        var body = json.readTree(response.getContentAsString());
        assertEquals(USERNAME, body.get("username").asString());
        assertEquals("Password456", body.get("password").asString());
        assertEquals("no-store", response.getHeader("Cache-Control"));
    }

    @Test
    void shouldGetProfile() throws Exception {
        when(gym.findTrainerByUsername(USERNAME)).thenReturn(trainer);
        when(gym.findAssignedTrainees(TRAINER_ID)).thenReturn(List.of(trainee));
        var response = mvc.perform(get(URL + "/{username}", USERNAME)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        var body = json.readTree(response.getContentAsString());
        assertEquals("Ana", body.get("firstName").asString());
        assertEquals("Fitness", body.get("specialization").get("trainingType").asString());
        assertEquals("Lucas.Smith", body.get("traineesList").get(0).get("username").asString());
        assertFalse(body.has("username"));
        assertFalse(body.has("password"));
    }

    @Test
    void shouldUpdateProfile() throws Exception {
        trainer.getUser().setLastName("Brown");
        when(gym.updateTrainer(USERNAME, "Ana", "Brown", true)).thenReturn(trainer);
        when(gym.findAssignedTrainees(TRAINER_ID)).thenReturn(List.of());
        var response = mvc.perform(put(URL + "/{username}", USERNAME).contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName":"Ana","lastName":"Brown","isActive":true}
                """)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        var body = json.readTree(response.getContentAsString());
        assertEquals(USERNAME, body.get("username").asString());
        assertEquals("Brown", body.get("lastName").asString());
        assertEquals(TYPE_ID.toString(), body.get("specialization").get("trainingTypeId").asString());
        verify(gym).updateTrainer(USERNAME, "Ana", "Brown", true);
    }

    @Test
    void shouldGetTrainingsWithFilters() throws Exception {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        Training training = new Training(trainee, trainer, "Morning session", type, from.atStartOfDay(), 60);
        when(gym.findTrainerTrainings(USERNAME, from, to, "Lucas")).thenReturn(List.of(training));
        var response = mvc.perform(get(URL + "/{username}/trainings", USERNAME)
                .param("fromDate", "2026-12-01").param("toDate", "2026-12-31")
                .param("traineeName", "Lucas")).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        var body = json.readTree(response.getContentAsString()).get(0);
        assertEquals("Morning session", body.get("trainingName").asString());
        assertEquals("Lucas Smith", body.get("traineeName").asString());
        verify(gym).findTrainerTrainings(USERNAME, from, to, "Lucas");
    }

    @Test
    void shouldGetTrainingsWithoutFilters() throws Exception {
        when(gym.findTrainerTrainings(USERNAME, null, null, null)).thenReturn(List.of());
        var response = mvc.perform(get(URL + "/{username}/trainings", USERNAME)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        assertEquals(0, json.readTree(response.getContentAsString()).size());
        verify(gym).findTrainerTrainings(USERNAME, null, null, null);
    }

    @Test
    void shouldChangeStatus() throws Exception {
        var response = mvc.perform(patch(URL + "/{username}/status", USERNAME).contentType(MediaType.APPLICATION_JSON).content("""
                {"isActive":false}
                """)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        verify(gym).changeTrainerStatus(USERNAME, false);
    }

    @Test
    void shouldRejectMissingSpecialization() throws Exception {
        var response = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName":"Ana","lastName":"Jones"}
                """)).andReturn().getResponse();
        assertEquals(400, response.getStatus());
        verifyNoInteractions(gym);
    }

    @Test
    void shouldReturnNotFound() throws Exception {
        when(gym.findTrainerByUsername(USERNAME)).thenThrow(new NoSuchElementException("Trainer not found"));
        var response = mvc.perform(get(URL + "/{username}", USERNAME)).andReturn().getResponse();
        assertEquals(404, response.getStatus());
    }

    @Test
    void shouldRejectRepeatedStatus() throws Exception {
        doThrow(new IllegalStateException("User is already inactive")).when(gym).changeTrainerStatus(USERNAME, false);
        var response = mvc.perform(patch(URL + "/{username}/status", USERNAME).contentType(MediaType.APPLICATION_JSON).content("""
                {"isActive":false}
                """)).andReturn().getResponse();
        assertEquals(409, response.getStatus());
    }
}
