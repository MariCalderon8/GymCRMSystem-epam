package com.epam.training.gym.controller;

import com.epam.training.gym.dto.common.ActiveStatusRequest;
import com.epam.training.gym.dto.common.RegistrationResponse;
import com.epam.training.gym.dto.trainee.*;
import com.epam.training.gym.dto.trainer.TrainerSummaryResponse;
import com.epam.training.gym.dto.trainer.TrainerUsernameRequest;
import com.epam.training.gym.facade.GymFacade;
import com.epam.training.gym.mapper.TraineeMapper;
import com.epam.training.gym.mapper.TrainerMapper;
import com.epam.training.gym.model.Trainee;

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
@RequestMapping("/api/v1/trainees")
@Tag(name = "Trainees", description = "Trainee management operations")
public class TraineeController {

    private final GymFacade gym;
    private final TraineeMapper traineeMapper;
    private final TrainerMapper trainerMapper;

    public TraineeController(GymFacade gym, TraineeMapper traineeMapper, TrainerMapper trainerMapper) {
        this.gym = gym;
        this.traineeMapper = traineeMapper;
        this.trainerMapper = trainerMapper;
    }

    @PostMapping
    @Operation(summary = "Register a trainee")
    @ApiResponse(responseCode = "200", description = "Trainee registered")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    public ResponseEntity<RegistrationResponse> register(
            @Valid @RequestBody TraineeRegistrationRequest request) {

        Trainee trainee = gym.createTrainee(request.firstName(), request.lastName(), request.dateOfBirth(), request.address());

        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(traineeMapper.toRegistrationResponse(trainee));
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get trainee profile")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Profile retrieved")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public ResponseEntity<TraineeProfileResponse> getProfile(
            @PathVariable("username") String username) {

        Trainee trainee = gym.findTraineeProfile(username);

        return ResponseEntity.ok(
                traineeMapper.toProfile(trainee, false)
        );
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update trainee profile")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Profile updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public ResponseEntity<TraineeProfileResponse> updateProfile(
            @PathVariable("username") String username,
            @Valid @RequestBody TraineeUpdateRequest request) {

        Trainee trainee = gym.updateTrainee(username, request.firstName(), request.lastName(), request.dateOfBirth(), request.address(), request.isActive());
        return ResponseEntity.ok(
                traineeMapper.toProfile(trainee, true)
        );
    }

    @DeleteMapping("/{username}")
    @Operation(summary = "Delete trainee profile")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Trainee deleted")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public ResponseEntity<Void> deleteProfile(
            @PathVariable("username") String username) {

        gym.deleteTrainee(username);

        return ResponseEntity.ok().build();
    }


    @GetMapping("/{username}/available-trainers")
    @Operation(summary = "Get active trainers not assigned to a trainee")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Trainers retrieved")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public ResponseEntity<List<TrainerSummaryResponse>> getAvailableTrainers(
            @PathVariable("username") String username) {

        return ResponseEntity.ok(
                gym.findUnassignedTrainers(username).stream()
                        .map(trainerMapper::toSummary)
                        .toList()
        );
    }

    @PutMapping("/{username}/trainers")
    @Operation(summary = "Update trainee trainer assignments")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Assignments updated")
    @ApiResponse(responseCode = "400", description = "Invalid trainer list")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Resource not found")
    public ResponseEntity<List<TrainerSummaryResponse>> updateTrainers(
            @PathVariable("username") String username,
            @Valid @RequestBody TrainerListRequest request) {

        List<String> trainerUsernames = request.trainersList().stream()
                .map(TrainerUsernameRequest::username)
                .toList();

        return ResponseEntity.ok(
                gym.updateTraineeTrainers(username, trainerUsernames)
                        .stream()
                        .map(trainerMapper::toSummary)
                        .toList()
        );
    }


    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get trainee trainings by optional criteria")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Trainings retrieved")
    @ApiResponse(responseCode = "400", description = "Invalid criteria")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public ResponseEntity<List<TraineeTrainingResponse>> getTrainings(
            @PathVariable("username") String username,

            @RequestParam(name = "fromDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(name = "toDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            @RequestParam(name = "trainerName", required = false)
            String trainerName,

            @RequestParam(name = "trainingType", required = false)
            String trainingType) {

        return ResponseEntity.ok(gym.findTraineeTrainings(username, fromDate, toDate, trainerName, trainingType)
                .stream()
                .map(traineeMapper::toTrainingResponse)
                .toList()
        );
    }

    @PatchMapping("/{username}/status")
    @Operation(summary = "Change trainee active status")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Status updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    @ApiResponse(responseCode = "409", description = "Conflicting status")
    public ResponseEntity<Void> changeStatus(
            @PathVariable("username") String username,
            @Valid @RequestBody ActiveStatusRequest request) {

        gym.changeTraineeStatus(username, request.isActive());
        return ResponseEntity.ok().build();
    }
}