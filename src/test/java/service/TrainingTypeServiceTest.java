package service;

import com.epam.training.gym.dao.TrainingTypeDao;
import com.epam.training.gym.model.TrainingType;
import com.epam.training.gym.service.TrainingTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TrainingTypeServiceTest {

    private TrainingTypeDao trainingTypeDao;
    private TrainingTypeService service;
    private TrainingType trainingType;
    private UUID id;

    @BeforeEach
    void setUp() {
        trainingTypeDao = mock(TrainingTypeDao.class);
        service = new TrainingTypeService(trainingTypeDao);
        trainingType = mock(TrainingType.class);
        id = UUID.randomUUID();
    }

    @Test
    void shouldFindTrainingTypeById() {
        when(trainingTypeDao.findById(id)).thenReturn(Optional.of(trainingType));
        assertSame(trainingType, service.findById(id));
    }

    @Test
    void shouldRejectMissingTrainingTypeById() {
        when(trainingTypeDao.findById(id)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.findById(id));
    }

    @Test
    void shouldFindTrainingTypeByName() {
        when(trainingTypeDao.findByName("Fitness")).thenReturn(Optional.of(trainingType));
        assertSame(trainingType, service.findByName("Fitness"));
    }

    @Test
    void shouldRejectMissingTrainingTypeByName() {
        when(trainingTypeDao.findByName("Missing")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.findByName("Missing"));
    }

    @Test
    void shouldFindAllTrainingTypes() {
        when(trainingTypeDao.findAll()).thenReturn(List.of(trainingType));
        assertEquals(List.of(trainingType), service.findAll());
    }
}
