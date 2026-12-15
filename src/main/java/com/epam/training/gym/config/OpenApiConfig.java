package com.epam.training.gym.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

import org.springframework.context.annotation.Configuration;

/**
 * Defines REST API metadata and the authentication scheme.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Gym CRM REST API",
                version = "1.0",
                description = "REST API for managing trainees, trainers and trainings"
        )
)
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic")
public class OpenApiConfig {
}