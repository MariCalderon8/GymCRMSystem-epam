package com.epam.training.gym;


import com.epam.training.gym.config.AppConfig;
import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.dao.TrainingDao;
import com.epam.training.gym.model.Trainee;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.util.UUID;

public class GymApplication {
    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class)) {

            TraineeDao traineeDao = context.getBean(TraineeDao.class);
            TrainerDao trainerDao = context.getBean(TrainerDao.class);
            TrainingDao trainingDao = context.getBean(TrainingDao.class);

            Trainee trainee = new Trainee(
                    UUID.randomUUID(),          // userId
                    "John",                     // firstName
                    "Smith",                    // lastName
                    "John.Smith",               // username
                    "aB3kL9mP2x",               // password
                    true,                       // active
                    UUID.randomUUID(),          // traineeId
                    LocalDate.of(2000, 5, 15),   // dateOfBirth
                    "123 Main Street"           // address
            );
            traineeDao.create(trainee);

            System.out.println(traineeDao.findAll());
            System.out.println(trainerDao.findAll());
            System.out.println(trainingDao.findAll());
        }
    }
}