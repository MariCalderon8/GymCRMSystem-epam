package com.epam.training.gym.config;

import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.Training;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class StorageConfig {

    @Bean
    public Map<UUID, Trainee> traineeMap(){
        return new HashMap<>();
    }

    @Bean
    public Map<UUID, Trainer> trainerMap(){
        return new HashMap<>();
    }

    @Bean
    public Map<UUID, Training> trainingMap(){
        return new HashMap<>();
    }
}
