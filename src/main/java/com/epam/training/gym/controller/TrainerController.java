package com.epam.training.gym.controller;

import com.epam.training.gym.dto.common.ActiveStatusRequest;
import com.epam.training.gym.dto.common.RegistrationResponse;
import com.epam.training.gym.dto.trainer.*;
import com.epam.training.gym.facade.GymFacade;
import com.epam.training.gym.mapper.TrainerMapper;
import com.epam.training.gym.model.Trainer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/trainers")
@Tag(name = "Trainers", description = "Trainer management operations")
public class TrainerController {

    private final GymFacade gym;
    private final TrainerMapper trainerMapper;

    public TrainerController(GymFacade gym, TrainerMapper trainerMapper) {
        this.gym = gym;
        this.trainerMapper = trainerMapper;
    }

    @PostMapping
    @Operation(summary = "Register a trainer")
    @ApiResponse(responseCode = "200", description = "Trainer registered")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Specialization not found")
    public ResponseEntity<RegistrationResponse> register(
            @Valid @RequestBody TrainerRegistrationRequest request) {

        Trainer trainer = gym.createTrainer(request.firstName(), request.lastName(), request.specialization());
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(trainerMapper.toRegistrationResponse(trainer));
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get trainer profile")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Profile retrieved")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainer not found")
    public ResponseEntity<TrainerProfileResponse> getProfile(
            @PathVariable("username") String username) {

        Trainer trainer = gym.findTrainerByUsername(username);
        return ResponseEntity.ok(
                trainerMapper.toProfile(
                        trainer,
                        gym.findAssignedTrainees(trainer.getId()),
                        false
                )
        );
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update trainer profile")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Profile updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainer not found")
    public ResponseEntity<TrainerProfileResponse> updateProfile(
            @PathVariable("username") String username,
            @Valid @RequestBody TrainerUpdateRequest request) {

        Trainer trainer = gym.updateTrainer(username, request.firstName(), request.lastName(), request.isActive());

        return ResponseEntity.ok(
                trainerMapper.toProfile(
                        trainer,
                        gym.findAssignedTrainees(trainer.getId()),
                        true
                )
        );
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get trainer trainings by optional criteria")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Trainings retrieved")
    @ApiResponse(responseCode = "400", description = "Invalid criteria")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public ResponseEntity<List<TrainerTrainingResponse>> getTrainings(
            @PathVariable("username") String username,

            @RequestParam(name = "fromDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(name = "toDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            @RequestParam(name = "traineeName", required = false)
            String traineeName) {

        return ResponseEntity.ok(
                gym.findTrainerTrainings(
                                username, fromDate, toDate, traineeName
                        )
                        .stream()
                        .map(trainerMapper::toTrainingResponse)
                        .toList()
        );
    }

    @PatchMapping("/{username}/status")
    @Operation(summary = "Change trainer active status")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Status updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainer not found")
    @ApiResponse(responseCode = "409", description = "Conflicting status")
    public ResponseEntity<Void> changeStatus(
            @PathVariable("username") String username,
            @Valid @RequestBody ActiveStatusRequest request) {

        gym.changeTrainerStatus(username, request.isActive());
        return ResponseEntity.ok().build();
    }
}