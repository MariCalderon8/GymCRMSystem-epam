package com.epam.training.gym.service;

import com.epam.training.gym.dao.TraineeDao;
import com.epam.training.gym.model.Trainee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class TraineeService{

    private TraineeDao traineeDao;
    private UserService userService;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        String username = userService.generateUsername(firstName, lastName);
        String password = userService.generatePassword();
        Trainee trainee = new Trainee(UUID.randomUUID(), firstName, lastName, username, password, true, UUID.randomUUID(), dateOfBirth, address);
        return traineeDao.create(trainee);
    }

    public Trainee findById(UUID traineeId) {
        return traineeDao.findById(traineeId).orElseThrow(() -> new NoSuchElementException("Trainee not found"));
    }

    public Trainee findByUsername(String username) {
        return traineeDao.findByUsername(username).orElseThrow(() -> new NoSuchElementException("Trainee not found"));
    }

    public List<Trainee> findAll() {
        return traineeDao.findAll();
    }

    public Trainee update(UUID traineeId, String firstName, String lastName, LocalDate dateOfBirth, String address, boolean active) {
        Trainee existing = findById(traineeId);
        userService.validateNames(firstName, lastName);
        Trainee updated = new Trainee(existing.getUserId(), firstName, lastName, existing.getUsername(), existing.getPassword(), active, existing.getTraineeId(), dateOfBirth, address);
        return traineeDao.update(updated);
    }

    public void delete(UUID traineeId) {
        if (!traineeDao.deleteById(traineeId)) {
            throw new NoSuchElementException("Trainee not found");
        }
    }

}
