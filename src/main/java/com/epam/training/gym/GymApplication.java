package com.epam.training.gym;


import com.epam.training.gym.config.AppConfig;
import com.epam.training.gym.facade.GymFacade;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class GymApplication {

    public static void main(String[] args) {

        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class)) {

            GymFacade gym = context.getBean(GymFacade.class);
            System.out.println("Trainees: " + gym.findAllTrainees().size());
            System.out.println("Trainers: " + gym.findAllTrainers().size());
            System.out.println("Trainings: " + gym.findAllTrainings().size());
        }
    }
}