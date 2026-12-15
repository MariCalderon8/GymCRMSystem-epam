package com.epam.training.gym.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthenticationController {

    @GetMapping("/login")
    @SecurityRequirement(name = "basicAuth")
    public ResponseEntity<Void> login() {
        return ResponseEntity.ok().build();
    }
}
