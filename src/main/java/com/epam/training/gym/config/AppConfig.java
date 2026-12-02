package com.epam.training.gym.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan(basePackages = "com.epam.training.gym")
@PropertySource("file:./config/application.properties")
public class AppConfig {
}
