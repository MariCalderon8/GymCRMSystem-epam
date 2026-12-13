package com.epam.training.gym.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "trainees")
public class Trainee{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column
    private String address;

    @OneToOne(
            fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.REMOVE},
            optional = false
    )
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @OneToMany(mappedBy = "trainee", cascade = CascadeType.REMOVE)
    private List<Training> trainings = new ArrayList<>();

    @OneToMany(
            mappedBy = "trainee",
            cascade = CascadeType.PERSIST,
            orphanRemoval = true
    )
    private List<TraineeTrainer> assignments = new ArrayList<>();

    protected Trainee() {}

    public Trainee(User user, LocalDate dateOfBirth, String address) {
        this.user = user;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
    }

    public User getUser(){
        return this.user;
    }

    public UUID getId(){
        return this.id;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<Trainer> getTrainers() {
        return assignments.stream()
                .map(TraineeTrainer::getTrainer)
                .toList();
    }

    public void updateTrainers(List<Trainer> trainers) {
        Set<UUID> requestedIds = trainers.stream()
                .map(Trainer::getId)
                .collect(Collectors.toSet());

        assignments.removeIf(assignment -> !requestedIds.contains(assignment.getTrainer().getId()));

        Set<UUID> assignedIds = assignments.stream()
                .map(assignment -> assignment.getTrainer().getId())
                .collect(Collectors.toSet());

        for (Trainer trainer : trainers) {
            if (assignedIds.add(trainer.getId())) {
                assignments.add(new TraineeTrainer(this, trainer));
            }
        }
    }
}
