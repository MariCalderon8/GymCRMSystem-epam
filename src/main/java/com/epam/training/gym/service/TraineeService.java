package com.epam.training.gym.service;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.dao.TrainerDao;
import com.epam.training.gym.model.Trainee;
import com.epam.training.gym.model.Trainer;
import com.epam.training.gym.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class TraineeService{

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final UserService userService;

    private static final Logger LOGGER = LoggerFactory.getLogger(TraineeService.class.getName());

    public TraineeService(TraineeDao traineeDao, TrainerDao trainerDao, UserService userService) {
        this.traineeDao = traineeDao;
        this.trainerDao = trainerDao;
        this.userService = userService;
    }

    @Transactional
    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        String username = userService.generateUsername(firstName, lastName);
        String password = userService.generatePassword();

        User user = new User(firstName, lastName, username, password);
        Trainee trainee = new Trainee(user, dateOfBirth, address);
        Trainee created = traineeDao.create(trainee);

        LOGGER.info("Trainee created successfully. ID: {}", trainee.getId());
        return created;
    }

    @Transactional(readOnly = true)
    public Trainee findById(UUID traineeId) {
        return traineeDao.findById(traineeId).orElseThrow(() -> {
            LOGGER.warn("Trainee not found. ID: {}", traineeId);
            return new NoSuchElementException("Trainee not found");
        });
    }

    @Transactional(readOnly = true)
    public Trainee findByUsername(String username) {
        return traineeDao.findByUsername(username).orElseThrow(() -> {
            LOGGER.warn("Trainee not found by username");
            return new NoSuchElementException("Trainee not found");
        });
    }

    @Transactional(readOnly = true)
    public Trainee findProfileByUsername(String username) {
        return traineeDao.findProfileByUsername(username)
                .orElseThrow(() -> {
                    LOGGER.warn("Trainee profile not found");
                    return new NoSuchElementException("Trainee not found");
                });
    }

    @Transactional(readOnly = true)
    public List<Trainee> findAll() {
        return traineeDao.findAll();
    }

    @Transactional
    public Trainee update(UUID traineeId, String firstName, String lastName, LocalDate dateOfBirth, String address, boolean active) {
        Trainee trainee = traineeDao.findById(traineeId)
                .orElseThrow(() -> {
                    LOGGER.warn("Trainee not found for update");
                    return new NoSuchElementException("Trainee not found");
                });

        userService.validateNames(firstName, lastName);

        User user = trainee.getUser();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setActive(active);

        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);

        LOGGER.info("Trainee updated successfully. ID: {}", trainee.getId());
        return trainee;
    }

    @Transactional
    public void delete(String username) {
        if (!traineeDao.deleteByUsername(username)) {
            LOGGER.warn("Trainee not found");
            throw new NoSuchElementException("Trainee not found");
        }

        LOGGER.info("Trainee deletion deleted successfully");
    }

    @Transactional(readOnly = true)
    public List<Trainer> findUnassignedTrainers(String username) {
        Trainee trainee = findByUsername(username);
        return trainerDao.findUnassignedByTraineeId(trainee.getId());
    }

    @Transactional(readOnly = true)
    public List<Trainee> findAssignedTrainees(UUID trainerId) {
        return traineeDao.findAssignedByTrainerId(trainerId);
    }

    @Transactional
    public List<Trainer> updateTrainers(String username, List<String> trainerUsernames) {
        if (trainerUsernames == null || trainerUsernames.stream().anyMatch(name -> name == null || name.isBlank())) {
            LOGGER.warn("Invalid trainers list");
            throw new IllegalArgumentException("Invalid trainers list");
        }

        Trainee trainee = findByUsername(username);
        List<Trainer> trainers = trainerUsernames.stream()
                .distinct()
                .map(name -> trainerDao.findByUsername(name).orElseThrow(
                        () -> new NoSuchElementException("Trainer not found"))
                ).toList();

        trainee.updateTrainers(trainers);
        LOGGER.info("Trainer assignments prepared for persistence");

        return trainee.getTrainers();
    }
}
