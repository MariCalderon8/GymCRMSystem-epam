package com.epam.training.gym;


import com.epam.training.gym.config.AppConfig;
import com.epam.training.gym.facade.GymFacade;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.Training;
import com.epam.training.gym.model.TrainingType;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.UUID;


public class GymApplication {

    public static void main(String[] args) {

//        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class); Scanner scanner = new Scanner(System.in)) {
//            GymFacade gym = context.getBean(GymFacade.class);
//
//            TrainingType fitness = new TrainingType(UUID.fromString("00000000-0000-0000-0000-000000000301"), "Fitness");
//            boolean running = true;
//            while (running) {
//
//                System.out.println("""
//
//                        ===== GYM CRM SYSTEM =====
//
//                        1. List trainees
//                        2. Create trainee
//                        3. Find trainee
//                        4. Update trainee
//                        5. Delete trainee
//
//                        6. List trainers
//                        7. Create trainer
//                        8. Find trainer
//                        9. Update trainer
//
//                        10. List trainings
//                        11. Create training
//                        12. Find training
//
//                        0. Exit
//                        """);
//
//                System.out.print("Select option: ");
//                String option = scanner.nextLine();
//
//                try {
//
//                    switch (option) {
//
//                        case "1" ->
//                                gym.findAllTrainees().forEach(t -> System.out.println(t.getUserId() + " | " + t.getUsername()));
//
//                        case "2" -> {
//                            System.out.print("First name: ");
//                            String firstName = scanner.nextLine();
//
//                            System.out.print("Last name: ");
//                            String lastName = scanner.nextLine();
//
//                            Trainee trainee = gym.createTrainee(firstName, lastName, LocalDate.of(2000, 1, 1), "Armenia");
//
//                            System.out.println("Created: " + trainee.getUsername());
//                        }
//
//                        case "3" -> {
//                            System.out.print("Username: ");
//                            Trainee trainee = gym.findTraineeByUsername(scanner.nextLine());
//
//                            System.out.println("Name: " + trainee.getFirstName());
//                            System.out.println("Last name: " + trainee.getLastName());
//                            System.out.println("Birth date: " + trainee.getDateOfBirth());
//                            System.out.println("Address: " + trainee.getAddress());
//                            System.out.println("Active: " + trainee.isActive());
//                        }
//
//                        case "4" -> {
//                            System.out.print("Username: ");
//                            Trainee trainee = gym.findTraineeByUsername(scanner.nextLine());
//
//                            System.out.print("New first name: ");
//                            String firstName = scanner.nextLine();
//
//                            gym.updateTrainee(trainee.getUserId(), firstName, trainee.getLastName(), trainee.getDateOfBirth(), trainee.getAddress(), trainee.isActive());
//                        }
//
//                        case "5" -> {
//                            System.out.print("Username: ");
//                            Trainee trainee = gym.findTraineeByUsername(scanner.nextLine());
//
//                            gym.deleteTrainee(trainee.getUserId());
//                        }
//
//                        case "6" ->
//                                gym.findAllTrainers().forEach(t -> System.out.println(t.getUserId() + " | " + t.getUsername()));
//
//                        case "7" -> {
//                            System.out.print("First name: ");
//                            String firstName = scanner.nextLine();
//
//                            System.out.print("Last name: ");
//                            String lastName = scanner.nextLine();
//
//                            Trainer trainer = gym.createTrainer(firstName, lastName, fitness);
//
//                            System.out.println("Created: " + trainer.getUsername());
//                        }
//
//                        case "8" -> {
//                            System.out.print("Username: ");
//                            Trainer trainer = gym.findTrainerByUsername(scanner.nextLine());
//
//                            System.out.println("Name: " + trainer.getFirstName());
//                            System.out.println("Last name: " + trainer.getLastName());
//                            System.out.println("Active: " + trainer.isActive());
//                        }
//
//                        case "9" -> {
//                            System.out.print("Username: ");
//                            Trainer trainer = gym.findTrainerByUsername(scanner.nextLine());
//
//                            System.out.print("New first name: ");
//                            String firstName = scanner.nextLine();
//
//                            gym.updateTrainer(trainer.getUserId(), firstName, trainer.getLastName(), trainer.isActive());
//                        }
//
//                        case "10" ->
//                                gym.findAllTrainings().forEach(t -> System.out.println(t.getID() + " | " + t.getTrainingName()));
//
//                        case "11" -> {
//                            System.out.print("Trainee username: ");
//                            Trainee trainee = gym.findTraineeByUsername(scanner.nextLine());
//
//                            System.out.print("Trainer username: ");
//                            Trainer trainer = gym.findTrainerByUsername(scanner.nextLine());
//
//                            System.out.print("Training name: ");
//                            String name = scanner.nextLine();
//
//                            gym.createTraining(trainee.getUserId(), trainer.getUserId(), name, trainer.getSpecialization(), LocalDateTime.now(), 60);
//                        }
//
//                        case "12" -> {
//                            System.out.print("Training ID: ");
//                            UUID id = UUID.fromString(scanner.nextLine());
//
//                            Training training = gym.findTrainingById(id);
//
//                            System.out.println("Name: " + training.getTrainingName());
//                            System.out.println("Trainee ID: " + training.getTraineeId());
//                            System.out.println("Trainer ID: " + training.getTrainerId());
//                        }
//
//                        case "0" -> running = false;
//
//                        default -> System.out.println("Invalid option");
//                    }
//
//                } catch (RuntimeException e) {
//                    System.out.println("Error: " + e.getMessage());
//                }
//            }
//        }
    }
}