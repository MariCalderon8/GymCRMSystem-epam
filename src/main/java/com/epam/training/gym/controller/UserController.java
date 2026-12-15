package com.epam.training.gym.controller;

import com.epam.training.gym.dto.user.ChangePasswordRequest;
import com.epam.training.gym.facade.GymFacade;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "User management operations")
public class UserController {

    private final GymFacade gym;

    public UserController(GymFacade gym) {
        this.gym = gym;
    }

    @PutMapping("/{username}/password")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Password changed")
    @ApiResponse(responseCode = "400", description = "Invalid request or incorrect current password")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<Void> changePassword(
            @PathVariable("username") String username,
            @Valid @RequestBody ChangePasswordRequest request) {

        gym.changePassword(username, request.oldPassword(), request.newPassword());
        return ResponseEntity.ok().build();
    }
}