package com.epam.training.gym;


import com.epam.training.gym.config.AppConfig;
import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.dao.TrainingDao;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.service.UserService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.util.UUID;

public class GymApplication {
    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            UserService userService = context.getBean(UserService.class);
            TraineeDao traineeDao = context.getBean(TraineeDao.class);

            System.out.println(userService.generateUsername("John", "Smith"));

            Trainee trainee = new Trainee(UUID.randomUUID(), "John", "Smith", "John.Smith", "aB3kL9mP2x", true, UUID.randomUUID(), LocalDate.of(2000, 5, 15), "123 Main Street");

            traineeDao.create(trainee);

            System.out.println(userService.generateUsername("John", "Smith"));

            String password = userService.generatePassword();

            System.out.println("Password length: " + password);
        }
    }
}