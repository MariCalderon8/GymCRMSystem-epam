package com.epam.training.gym.controller;

import com.epam.training.gym.dto.training.TrainingCreateRequest;
import com.epam.training.gym.facade.GymFacade;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/trainings")
@Tag(name = "Trainings", description = "Training management operations")
public class TrainingController {

    private final GymFacade gym;

    public TrainingController(GymFacade gym) {
        this.gym = gym;
    }

    @PostMapping
    @Operation(summary = "Add a training")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Training created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainee or trainer not found")
    public ResponseEntity<Void> createTraining(
            @Valid @RequestBody TrainingCreateRequest request) {

        gym.createTraining(request.traineeUsername(), request.trainerUsername(), request.trainingName(), request.trainingDate().atStartOfDay(), request.trainingDuration());
        return ResponseEntity.ok().build();
    }
}