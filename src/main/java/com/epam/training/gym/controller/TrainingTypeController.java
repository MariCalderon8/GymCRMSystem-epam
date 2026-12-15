package com.epam.training.gym.controller;

import com.epam.training.gym.dto.trainingtype.TrainingTypeResponse;
import com.epam.training.gym.facade.GymFacade;
import com.epam.training.gym.mapper.TrainingTypeMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/training-types")
@Tag(name = "Training Types", description = "Training type catalog")
public class TrainingTypeController {

    private final GymFacade gym;
    private final TrainingTypeMapper trainingTypeMapper;

    public TrainingTypeController(GymFacade gym, TrainingTypeMapper trainingTypeMapper) {
        this.gym = gym;
        this.trainingTypeMapper = trainingTypeMapper;
    }

    @GetMapping
    @Operation(summary = "Get all training types")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Training types retrieved")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public ResponseEntity<List<TrainingTypeResponse>> getTrainingTypes() {

        return ResponseEntity.ok(gym.findAllTrainingTypes()
                .stream()
                .map(trainingTypeMapper::toResponse)
                .toList()
        );
    }
}