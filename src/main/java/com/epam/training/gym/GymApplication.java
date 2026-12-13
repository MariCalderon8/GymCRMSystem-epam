//package com.epam.training.gym;
//
//
//import com.epam.training.gym.config.AppConfig;
//import com.epam.training.gym.facade.GymFacade;
//import com.epam.training.gym.model.*;
//import org.springframework.context.annotation.AnnotationConfigApplicationContext;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Scanner;
//import java.util.UUID;
//
//
//public class GymApplication {
//
//    private final GymFacade gym;
//    private final Scanner scanner;
//
//    private GymApplication(GymFacade gym, Scanner scanner) {
//        this.gym = gym;
//        this.scanner = scanner;
//    }
//
//    public static void main(String[] args) {
//        try (AnnotationConfigApplicationContext context =
//                     new AnnotationConfigApplicationContext(AppConfig.class);
//             Scanner scanner = new Scanner(System.in)) {
//
//            new GymApplication(
//                    context.getBean(GymFacade.class), scanner
//            ).run();
//        }
//    }
//
//    private void run() {
//        boolean running = true;
//
//        while (running) {
//            String option = ask("""
//
//                    ===== GYM CRM SYSTEM =====
//
//                    1. Register trainee
//                    2. Register trainer
//                    3. Login
//                    0. Exit
//
//                    Select option:""");
//
//            try {
//                switch (option) {
//                    case "1" -> registerTrainee();
//                    case "2" -> registerTrainer();
//                    case "3" -> login();
//                    case "0" -> running = false;
//                    default -> System.out.println("Invalid option");
//                }
//            } catch (RuntimeException e) {
//                System.out.println("Error: " + e.getMessage());
//            }
//        }
//    }
//
//    // REGISTRATION AND AUTHENTICATION
//
//    private void registerTrainee() {
//        Trainee trainee = gym.createTrainee(
//                ask("First name:"),
//                ask("Last name:"),
//                askDate("Date of birth (yyyy-mm-dd, optional):"),
//                ask("Address (optional):")
//        );
//
//        printCredentials(trainee.getUser());
//    }
//
//    private void registerTrainer() {
//        String firstName = ask("First name:");
//        String lastName = ask("Last name:");
//        TrainingType specialization = askTrainingType();
//
//        Trainer trainer = gym.createTrainer(
//                firstName, lastName, specialization.getId()
//        );
//
//        printCredentials(trainer.getUser());
//    }
//
//    private void login() {
//        String username = ask("Username:");
//
//        System.out.print("Password: ");
//        String password = scanner.nextLine();
//
//        if (!gym.login(username, password)) {
//            System.out.println("Invalid credentials");
//            return;
//        }
//
//        System.out.println("Login successful");
//        sessionMenu();
//    }
//
//    // AUTHENTICATED OPERATIONS
//
//    private void sessionMenu() {
//
//        while (gym.isAuthenticated()) {
//
//            System.out.println("\nLogged in as: " +
//                    gym.getLoggedInUsername());
//
//            String option = ask("""
//
//        TRAINEES
//        1. List trainees
//        2. Find trainee
//        3. Update trainee
//        4. Delete trainee
//        5. Find unassigned trainers
//        6. Update trainee trainers
//
//        TRAINERS
//        7. List trainers
//        8. Find trainer
//        9. Update trainer
//
//        TRAININGS
//        10. List trainings
//        11. Add training
//        12. Find training
//        13. Find trainee trainings
//        14. Find trainer trainings
//
//        USER
//        15. Change password
//        16. Activate user
//        17. Deactivate user
//
//        0. Logout
//
//        Select option:""");
//
//            try {
//                switch (option) {
//                    case "1" -> printTrainees(gym.findAllTrainees());
//                    case "2" -> findTrainee();
//                    case "3" -> updateTrainee();
//                    case "4" -> deleteTrainee();
//                    case "5" -> printTrainers(gym.findUnassignedTrainers(askUsername()));
//                    case "6" -> updateTraineeTrainers();
//
//                    case "7" -> printTrainers(gym.findAllTrainers());
//                    case "8" -> findTrainer();
//                    case "9" -> updateTrainer();
//
//                    case "10" -> printTrainings(gym.findAllTrainings());
//                    case "11" -> addTraining();
//                    case "12" -> findTraining();
//                    case "13" -> findTraineeTrainings();
//                    case "14" -> findTrainerTrainings();
//
//                    case "15" -> changePassword();
//                    case "16" -> {
//                        gym.activateUser(askUsername());
//                        System.out.println("User activated successfully");
//                    }
//                    case "17" -> {
//                        gym.deactivateUser(askUsername());
//                        System.out.println("User deactivated successfully");
//                    }
//
//                    case "0" -> gym.logout();
//
//                    default -> System.out.println("Invalid option");
//                }
//            } catch (RuntimeException e) {
//                System.out.println("Error: " + e.getMessage());
//            }
//        }
//    }
//
//    // TRAINEE OPERATIONS
//
//    private void findTrainee() {
//        Trainee trainee = gym.findTraineeByUsername(askUsername());
//
//        printUser(trainee.getUser());
//
//        System.out.println("Birth date: " + trainee.getDateOfBirth());
//        System.out.println("Address: " + trainee.getAddress());
//    }
//
//    private void updateTrainee() {
//        Trainee trainee = gym.findTraineeByUsername(askUsername());
//
//        gym.updateTrainee(
//                trainee.getId(),
//                ask("First name:"),
//                ask("Last name:"),
//                askDate("Date of birth (yyyy-mm-dd, optional):"),
//                ask("Address (optional):"),
//                trainee.getUser().isActive()
//        );
//
//        System.out.println("Trainee updated successfully");
//    }
//
//    private void deleteTrainee() {
//        String username = askUsername();
//        boolean deletingLoggedUser = username.equals(gym.getLoggedInUsername());
//
//        gym.deleteTrainee(username);
//        System.out.println("Trainee deleted successfully");
//        if (deletingLoggedUser && gym.isAuthenticated()) {
//            gym.logout();
//        }
//    }
//
//    private void updateTraineeTrainers() {
//        String username = askUsername();
//
//        String input = ask("Trainer usernames separated by commas (empty to remove all):");
//
//        List<String> trainerUsernames = input.isBlank()
//                ? List.of()
//                : Arrays.stream(input.split(",", -1))
//                .map(String::trim)
//                .toList();
//
//        printTrainers(gym.updateTraineeTrainers(username, trainerUsernames));
//        System.out.println("Trainer assignments updated successfully");
//    }
//
//    // TRAINER OPERATIONS
//
//    private void findTrainer() {
//        Trainer trainer = gym.findTrainerByUsername(askUsername());
//        printUser(trainer.getUser());
//        System.out.println("Specialization: " + trainer.getSpecialization().getName());
//    }
//
//    private void updateTrainer() {
//        Trainer trainer = gym.findTrainerByUsername(askUsername());
//
//        gym.updateTrainer(
//                trainer.getId(),
//                ask("First name:"),
//                ask("Last name:"),
//                trainer.getUser().isActive(),
//                askTrainingType().getId()
//        );
//
//        System.out.println("Trainer updated successfully");
//    }
//
//    // TRAINING OPERATIONS
//
//    private void addTraining() {
//        Trainee trainee = gym.findTraineeByUsername(
//                ask("Trainee username:")
//        );
//
//        Trainer trainer = gym.findTrainerByUsername(
//                ask("Trainer username:")
//        );
//
//        gym.createTraining(
//                trainee.getId(),
//                trainer.getId(),
//                ask("Training name:"),
//                askTrainingType().getId(),
//                askDateTime("Date (yyyy-mm-ddTHH:mm):"),
//                Integer.parseInt(ask("Duration (minutes):"))
//        );
//
//        System.out.println("Training created successfully");
//    }
//
//    private void findTraining() {
//        UUID id = UUID.fromString(ask("Training ID:"));
//
//        printTraining(gym.findTrainingById(id));
//    }
//
//    private void findTraineeTrainings() {
//        printTrainings(gym.findTraineeTrainings(
//                askUsername(),
//                askOptionalDate("From date (yyyy-MM-dd, optional):"),
//                askOptionalDate("To date (yyyy-MM-dd, optional):"),
//                ask("Trainer name (optional):"),
//                ask("Training type (optional):")
//        ));
//    }
//
//    private void findTrainerTrainings() {
//        printTrainings(gym.findTrainerTrainings(
//                askUsername(),
//                askOptionalDate("From date (yyyy-MM-dd, optional):"),
//                askOptionalDate("To date (yyyy-MM-dd, optional):"),
//                ask("Trainee name (optional):")
//        ));
//    }
//
//    private LocalDate askOptionalDate(String message) {
//        String value = ask(message);
//        return value.isBlank() ? null : LocalDate.parse(value);
//    }
//
//    // USERS OPERATIONS
//
//    private void changePassword() {
//        gym.changePassword(askUsername(), ask("Current password:"), ask("New password:"));
//        System.out.println("Password changed successfully");
//    }
//
//    // INPUT HELPERS
//
//    private String ask(String prompt) {
//        System.out.print(prompt + " ");
//        return scanner.nextLine().trim();
//    }
//
//    private String askUsername() {
//        return ask("Profile username:");
//    }
//
//    private LocalDate askDate(String prompt) {
//        String value = ask(prompt);
//
//        return value.isEmpty() ? null : LocalDate.parse(value);
//    }
//
//    private LocalDateTime askDateTime(String prompt) {
//        return LocalDateTime.parse(ask(prompt));
//    }
//
//    private TrainingType askTrainingType() {
//        List<TrainingType> types = gym.findAllTrainingTypes();
//
//        if (types.isEmpty()) {
//            throw new IllegalStateException("No training types available");
//        }
//
//        for (int i = 0; i < types.size(); i++) {
//            System.out.println(
//                    (i + 1) + ". " + types.get(i).getName()
//            );
//        }
//
//        int selection = Integer.parseInt(ask("Training type:"));
//
//        if (selection < 1 || selection > types.size()) {
//            throw new IllegalArgumentException("Invalid training type");
//        }
//
//        return types.get(selection - 1);
//    }
//
//
//    // OUTPUT HELPERS
//
//    private void printCredentials(User user) {
//        System.out.println("Profile created successfully");
//        System.out.println("Username: " + user.getUsername());
//        System.out.println("Password: " + user.getPassword());
//    }
//
//    private void printUser(User user) {
//        System.out.println("Username: " + user.getUsername());
//        System.out.println("First name: " + user.getFirstName());
//        System.out.println("Last name: " + user.getLastName());
//        System.out.println("Active: " + user.isActive());
//    }
//
//    private void printTrainees(List<Trainee> trainees) {
//        trainees.forEach(t -> System.out.println(t.getId() + " | " + t.getUser().getUsername()));
//    }
//
//    private void printTrainers(List<Trainer> trainers) {
//        trainers.forEach(t -> System.out.println(t.getId() + " | " +
//                t.getUser().getUsername() + " | " +
//                t.getSpecialization().getName()
//        ));
//    }
//
//    private void printTrainings(List<Training> trainings) {
//        trainings.forEach(this::printTraining);
//    }
//
//    private void printTraining(Training training) {
//        System.out.println(training.getId() + " | " +
//                training.getTrainingDate() + " | " +
//                training.getTrainingName() + " | " +
//                training.getTrainingType().getName() + " | " +
//                training.getTrainee().getUser().getUsername() + " | " +
//                training.getTrainer().getUser().getUsername() + " | " +
//                training.getTrainingDuration() + " min"
//        );
//    }
//}