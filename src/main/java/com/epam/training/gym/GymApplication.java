package com.epam.training.gym;


import com.epam.training.gym.config.AppConfig;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.Training;
import com.epam.training.gym.model.TrainingType;
import com.epam.training.gym.service.TraineeService;
import com.epam.training.gym.service.TrainerService;
import com.epam.training.gym.service.TrainingService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class GymApplication {
    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class)) {

            TraineeService traineeService = context.getBean(TraineeService.class);
            TrainerService trainerService = context.getBean(TrainerService.class);
            TrainingService trainingService = context.getBean(TrainingService.class);
            TrainingType fitness = new TrainingType(UUID.randomUUID(), "Fitness");

            Trainee trainee1 = traineeService.create("pepito", "perez", LocalDate.of(2000, 5, 15), "123 Main Street");
            Trainer trainer1 = trainerService.create("pepito", "perez", fitness);
            Trainee trainee2 = traineeService.create("fulanita", "fernandez", LocalDate.of(2002, 8, 20), "456 Main Street");
            Training training = trainingService.create(trainee1.getTraineeId(), trainer1.getTrainerId(), "Cardio", fitness, LocalDateTime.now(), 30);

            System.out.println(trainee1.getUsername());
            System.out.println(trainer1.getUsername());
            System.out.println(trainee2.getUsername());

            System.out.println(trainee1.getPassword());
            System.out.println(trainer1.getPassword());
            System.out.println(trainee2.getPassword());

            System.out.println(trainingService.findById(training.getID()).getTrainingName());
        }
    }
}