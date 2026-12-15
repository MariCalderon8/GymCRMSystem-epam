package controller;

import com.epam.training.gym.controller.TraineeController;
import com.epam.training.gym.exception.GlobalExceptionHandler;
import com.epam.training.gym.facade.GymFacade;
import com.epam.training.gym.mapper.TraineeMapper;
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

class TraineeControllerTest {
    private static final String URL = "/api/v1/trainees";
    private static final String USERNAME = "Lucas.Smith";
    private static final LocalDate BIRTH_DATE = LocalDate.of(2000, 5, 10);
    private final JsonMapper json = JsonMapper.builder().build();
    private GymFacade gym;
    private MockMvc mvc;
    private Trainee trainee;
    private Trainer trainer;
    private TrainingType type;

    @BeforeEach
    void setUp() {
        gym = mock(GymFacade.class);
        type = mock(TrainingType.class);
        when(type.getId()).thenReturn(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        when(type.getName()).thenReturn("Fitness");
        trainee = new Trainee(new User("Lucas", "Smith", USERNAME, "Password123"), BIRTH_DATE, "Armenia");
        trainer = new Trainer(new User("Ana", "Jones", "Ana.Jones", "Password456"), type);
        TrainerMapper trainerMapper = new TrainerMapper(new TrainingTypeMapper());
        mvc = MockMvcBuilders.standaloneSetup(new TraineeController(gym, new TraineeMapper(trainerMapper), trainerMapper))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldRegisterTrainee() throws Exception {
        when(gym.createTrainee("Lucas", "Smith", BIRTH_DATE, "Armenia")).thenReturn(trainee);
        var response = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName":"Lucas","lastName":"Smith","dateOfBirth":"2000-05-10","address":"Armenia"}
                """)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        var body = json.readTree(response.getContentAsString());
        assertEquals(USERNAME, body.get("username").asString());
        assertEquals("Password123", body.get("password").asString());
        assertEquals("no-store", response.getHeader("Cache-Control"));
    }

    @Test
    void shouldGetProfile() throws Exception {
        trainee.updateTrainers(List.of(trainer));
        when(gym.findTraineeProfile(USERNAME)).thenReturn(trainee);
        var response = mvc.perform(get(URL + "/{username}", USERNAME)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        var body = json.readTree(response.getContentAsString());
        assertEquals("Lucas", body.get("firstName").asString());
        assertEquals("2000-05-10", body.get("dateOfBirth").asString());
        assertTrue(body.get("isActive").asBoolean());
        assertEquals("Ana.Jones", body.get("trainersList").get(0).get("username").asString());
        assertFalse(body.has("username"));
        assertFalse(body.has("password"));
    }

    @Test
    void shouldUpdateProfile() throws Exception {
        trainee.setAddress("Calarca");
        when(gym.updateTrainee(USERNAME, "Lucas", "Smith", BIRTH_DATE, "Calarca", true)).thenReturn(trainee);
        var response = mvc.perform(put(URL + "/{username}", USERNAME).contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName":"Lucas","lastName":"Smith","dateOfBirth":"2000-05-10","address":"Calarca","isActive":true}
                """)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        var body = json.readTree(response.getContentAsString());
        assertEquals(USERNAME, body.get("username").asString());
        assertEquals("Calarca", body.get("address").asString());
        verify(gym).updateTrainee(USERNAME, "Lucas", "Smith", BIRTH_DATE, "Calarca", true);
    }

    @Test
    void shouldDeleteTrainee() throws Exception {
        var response = mvc.perform(delete(URL + "/{username}", USERNAME)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        assertTrue(response.getContentAsString().isEmpty());
        verify(gym).deleteTrainee(USERNAME);
    }

    @Test
    void shouldGetAvailableTrainers() throws Exception {
        when(gym.findUnassignedTrainers(USERNAME)).thenReturn(List.of(trainer));
        var response = mvc.perform(get(URL + "/{username}/available-trainers", USERNAME)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        var body = json.readTree(response.getContentAsString());
        assertEquals(1, body.size());
        assertEquals("Ana.Jones", body.get(0).get("username").asString());
    }

    @Test
    void shouldUpdateTrainerAssignments() throws Exception {
        when(gym.updateTraineeTrainers(USERNAME, List.of("Ana.Jones"))).thenReturn(List.of(trainer));
        var response = mvc.perform(put(URL + "/{username}/trainers", USERNAME).contentType(MediaType.APPLICATION_JSON).content("""
                {"trainersList":[{"username":"Ana.Jones"}]}
                """)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        assertEquals("Ana.Jones", json.readTree(response.getContentAsString()).get(0).get("username").asString());
        verify(gym).updateTraineeTrainers(USERNAME, List.of("Ana.Jones"));
    }

    @Test
    void shouldGetTrainingsWithFilters() throws Exception {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        Training training = new Training(trainee, trainer, "Morning session", type, from.atStartOfDay(), 60);
        when(gym.findTraineeTrainings(USERNAME, from, to, "Ana", "Fitness")).thenReturn(List.of(training));
        var response = mvc.perform(get(URL + "/{username}/trainings", USERNAME)
                .param("fromDate", "2026-12-01").param("toDate", "2026-12-31")
                .param("trainerName", "Ana").param("trainingType", "Fitness")).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        var body = json.readTree(response.getContentAsString()).get(0);
        assertEquals("Morning session", body.get("trainingName").asString());
        assertEquals("Ana Jones", body.get("trainerName").asString());
        assertEquals(60, body.get("trainingDuration").asInt());
        verify(gym).findTraineeTrainings(USERNAME, from, to, "Ana", "Fitness");
    }

    @Test
    void shouldGetTrainingsWithoutFilters() throws Exception {
        when(gym.findTraineeTrainings(USERNAME, null, null, null, null)).thenReturn(List.of());
        var response = mvc.perform(get(URL + "/{username}/trainings", USERNAME)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        assertEquals(0, json.readTree(response.getContentAsString()).size());
        verify(gym).findTraineeTrainings(USERNAME, null, null, null, null);
    }

    @Test
    void shouldChangeStatus() throws Exception {
        var response = mvc.perform(patch(URL + "/{username}/status", USERNAME).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"isActive":false}
                        """)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        verify(gym).changeTraineeStatus(USERNAME, false);
    }

    @Test
    void shouldRejectMissingFirstName() throws Exception {
        var response = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("""
                {"lastName":"Smith"}
                """)).andReturn().getResponse();
        assertEquals(400, response.getStatus());
        verifyNoInteractions(gym);
    }

    @Test
    void shouldReturnNotFound() throws Exception {
        when(gym.findTraineeProfile(USERNAME)).thenThrow(new NoSuchElementException("Trainee not found"));
        var response = mvc.perform(get(URL + "/{username}", USERNAME)).andReturn().getResponse();
        assertEquals(404, response.getStatus());
    }

    @Test
    void shouldRejectRepeatedStatus() throws Exception {
        doThrow(new IllegalStateException("User is already inactive")).when(gym).changeTraineeStatus(USERNAME, false);
        var response = mvc.perform(patch(URL + "/{username}/status", USERNAME).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"isActive":false}
                        """)).andReturn().getResponse();
        assertEquals(409, response.getStatus());
    }
}
