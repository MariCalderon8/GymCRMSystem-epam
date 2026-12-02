package config;

import com.epam.training.gym.config.StorageInitializer;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.Training;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class StorageInitializerTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldLoadStorageFromFile() throws IOException {
        Path file = tempDir.resolve("preload-data");
        Files.writeString(file, """
                TRAINEE|00000000-0000-0000-0000-000000000001|Felipe|Gomez|Felipe.Gomez|Abc1234567|true|2000-05-15|Armenia
                TRAINER|00000000-0000-0000-0000-000000000002|Carlos|Perez|Carlos.Perez|Abc1234567|true|00000000-0000-0000-0000-000000000301|Fitness
                TRAINING|00000000-0000-0000-0000-000000000401|00000000-0000-0000-0000-000000000001|00000000-0000-0000-0000-000000000002|Morning fitness|00000000-0000-0000-0000-000000000301|Fitness|2026-12-02T08:00:00|60
                """);

        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(
                new MapPropertySource(
                        "testProperties",
                        Map.of("gym.storage.path", file.toString())
                )
        );
        StorageInitializer initializer = new StorageInitializer();
        Map<UUID, Trainee> traineeMap = new HashMap<>();
        Map<UUID, Trainer> trainerMap = new HashMap<>();
        Map<UUID, Training> trainingMap = new HashMap<>();

        initializer.setEnvironment(environment);
        initializer.postProcessBeforeInitialization(traineeMap, "traineeMap");
        initializer.postProcessBeforeInitialization(trainerMap, "trainerMap");
        initializer.postProcessBeforeInitialization(trainingMap, "trainingMap");

        assertEquals(1, traineeMap.size());
        assertEquals(1, trainerMap.size());
        assertEquals(1, trainingMap.size());
        Trainee trainee = traineeMap.get(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        Trainer trainer = trainerMap.get(UUID.fromString("00000000-0000-0000-0000-000000000002"));
        Training training = trainingMap.get(UUID.fromString("00000000-0000-0000-0000-000000000401"));

        assertNotNull(trainee);
        assertNotNull(trainer);
        assertNotNull(training);

        assertEquals("Felipe.Gomez", trainee.getUsername());
        assertEquals("Carlos.Perez", trainer.getUsername());
        assertEquals("Morning fitness", training.getTrainingName());

        assertEquals(trainee.getUserId(), training.getTraineeId());
        assertEquals(trainer.getUserId(), training.getTrainerId());
    }
}