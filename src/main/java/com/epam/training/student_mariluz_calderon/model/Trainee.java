package com.epam.training.student_mariluz_calderon.model;

import java.time.LocalDate;
import java.util.UUID;

public class Trainee extends User{

    private UUID traineeId;
    private LocalDate dateOfBirth;
    private String address;

    public Trainee(UUID userId, String firstName, String lastName, String username, String password, boolean active, UUID traineeId, LocalDate dateOfBirth, String address) {
        super(userId, firstName, lastName, username, password, active);
        this.traineeId = traineeId;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
    }

    public UUID getTraineeId() {
        return traineeId;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getAddress() {
        return address;
    }
}
