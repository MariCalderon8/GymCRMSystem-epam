package com.epam.training.gym;


import com.epam.training.gym.config.AppConfig;
import com.epam.training.gym.facade.GymFacade;
import com.epam.training.gym.model.*;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;


public class GymApplication {

    public static void main(String[] args) {

        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class); Scanner scanner = new Scanner(System.in)) {

            GymFacade gym = context.getBean(GymFacade.class);
            boolean running = true;

            while (running) {

                System.out.println("""
                        
                        ===== GYM CRM SYSTEM =====
                        
                        1. List trainees
                        2. Create trainee
                        3. Find trainee
                        4. Update trainee
                        5. Delete trainee
                        
                        6. List trainers
                        7. Create trainer
                        8. Find trainer
                        9. Update trainer
                        
                        10. List trainings
                        11. Create training
                        12. Find training
                        
                        0. Exit
                        """);

                System.out.print("Select option: ");
                String option = scanner.nextLine();

                try {
                    switch (option) {
                        case "1" ->
                                gym.findAllTrainees().forEach(t -> System.out.println(t.getId() + " | " + t.getUser().getUsername()));

                        case "2" -> {
                            System.out.print("First name: ");
                            String firstName = scanner.nextLine();

                            System.out.print("Last name: ");
                            String lastName = scanner.nextLine();

                            Trainee trainee = gym.createTrainee(firstName, lastName, LocalDate.of(2000, 1, 1), "Armenia");

                            System.out.println("Created: " + trainee.getUser().getUsername());
                            System.out.println("ID: " + trainee.getId());
                        }

                        case "3" -> {
                            System.out.print("Username: ");
                            Trainee trainee = gym.findTraineeByUsername(scanner.nextLine());

                            User user = trainee.getUser();

                            System.out.println("ID: " + trainee.getId());
                            System.out.println("Name: " + user.getFirstName());
                            System.out.println("Last name: " + user.getLastName());
                            System.out.println("Birth date: " + trainee.getDateOfBirth());
                            System.out.println("Address: " + trainee.getAddress());
                            System.out.println("Active: " + user.isActive());
                        }

                        case "4" -> {
                            System.out.print("Username: ");
                            Trainee trainee = gym.findTraineeByUsername(scanner.nextLine());

                            System.out.print("New first name: ");
                            String firstName = scanner.nextLine();

                            User user = trainee.getUser();

                            gym.updateTrainee(trainee.getId(), firstName, user.getLastName(), trainee.getDateOfBirth(), trainee.getAddress(), user.isActive());

                            System.out.println("Trainee updated successfully");
                        }

                        case "5" -> {
                            System.out.print("Username: ");
                            Trainee trainee = gym.findTraineeByUsername(scanner.nextLine());

                            gym.deleteTrainee(trainee.getId());

                            System.out.println("Trainee deleted successfully");
                        }

                        case "6" -> gym.findAllTrainers().forEach(t -> System.out.println(t.getId() + " | " + t.getUser().getUsername() + " | " + t.getSpecialization().getName()));

                        case "7" -> {
                            System.out.print("First name: ");
                            String firstName = scanner.nextLine();

                            System.out.print("Last name: ");
                            String lastName = scanner.nextLine();

                            List<TrainingType> trainingTypes = gym.findAllTrainingTypes();

                            if (trainingTypes.isEmpty()) {
                                System.out.println("No specializations available");
                                break;
                            }

                            System.out.println("\nAvailable specializations:");
                            for (int i = 0; i < trainingTypes.size(); i++) {
                                System.out.println((i + 1) + ". " +
                                        trainingTypes.get(i).getName());
                            }

                            System.out.print("Select specialization: ");
                            int selection = Integer.parseInt(scanner.nextLine());

                            if (selection < 1 || selection > trainingTypes.size()) {
                                System.out.println("Invalid specialization");
                                break;
                            }

                            TrainingType specialization = trainingTypes.get(selection - 1);
                            Trainer trainer = gym.createTrainer(firstName, lastName, specialization.getId());

                            System.out.println("Created: " + trainer.getUser().getUsername());
                            System.out.println("ID: " + trainer.getId());
                            System.out.println("Specialization: " + specialization.getName());
                        }

                        case "8" -> {
                            System.out.print("Username: ");
                            Trainer trainer = gym.findTrainerByUsername(scanner.nextLine());

                            User user = trainer.getUser();

                            System.out.println("ID: " + trainer.getId());
                            System.out.println("Name: " + user.getFirstName());
                            System.out.println("Last name: " + user.getLastName());
                            System.out.println("Specialization: " + trainer.getSpecialization().getName());
                            System.out.println("Active: " + user.isActive());
                        }

                        case "9" -> {
                            System.out.print("Username: ");
                            Trainer trainer = gym.findTrainerByUsername(scanner.nextLine());

                            System.out.print("New first name: ");
                            String firstName = scanner.nextLine();

                            User user = trainer.getUser();

                            gym.updateTrainer(trainer.getId(), firstName, user.getLastName(), user.isActive(), trainer.getSpecialization().getId());

                            System.out.println("Trainer updated successfully");
                        }

                        case "10" -> gym.findAllTrainings().forEach(t -> System.out.println(t.getId() + " | " + t.getTrainingName() + " | " + t.getTrainee().getUser().getUsername() + " | " + t.getTrainer().getUser().getUsername() + " | " + t.getTrainingType().getName()));

                        case "11" -> {
                            System.out.print("Trainee username: ");
                            Trainee trainee = gym.findTraineeByUsername(scanner.nextLine());

                            System.out.print("Trainer username: ");
                            Trainer trainer = gym.findTrainerByUsername(scanner.nextLine());

                            System.out.print("Training name: ");
                            String name = scanner.nextLine();

                            Training training = gym.createTraining(trainee.getId(), trainer.getId(), name, trainer.getSpecialization().getId(), LocalDateTime.now(), 60);

                            System.out.println("Training created successfully");
                            System.out.println("ID: " + training.getId());
                        }

                        case "12" -> {
                            System.out.print("Training ID: ");
                            UUID id = UUID.fromString(scanner.nextLine());

                            Training training = gym.findTrainingById(id);

                            System.out.println("ID: " + training.getId());
                            System.out.println("Name: " + training.getTrainingName());
                            System.out.println("Trainee ID: " + training.getTrainee().getId());
                            System.out.println("Trainee username: " + training.getTrainee().getUser().getUsername());
                            System.out.println("Trainer ID: " + training.getTrainer().getId());
                            System.out.println("Trainer username: " + training.getTrainer().getUser().getUsername());
                            System.out.println("Training type: " + training.getTrainingType().getName());
                            System.out.println("Date: " + training.getTrainingDate());
                            System.out.println("Duration: " + training.getTrainingDuration() + " minutes");
                        }

                        case "0" -> running = false;

                        default -> System.out.println("Invalid option");
                    }

                } catch (RuntimeException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
    }
}