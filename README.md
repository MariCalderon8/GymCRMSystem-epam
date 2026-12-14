# Gym CRM System

## Overview

Gym CRM System is a Java application built with Spring Core to manage trainees, trainers, and training sessions.

The project implements a layered architecture using Spring Dependency Injection (DI) and Inversion of Control (IoC). Data is stored in memory using Java Maps and initialized from an external file during application startup.

## Technologies

- Java 21
- Spring Framework (Spring Core)
- Maven
- JUnit 5

## Project Structure

```text
GymCRMSystem/
├── config/
│   └── application.properties
├── data/
│   └── preload-data
├── src/
│   ├── main/java/com/epam/training/gym/
│   │   ├── config/
│   │   ├── dao/
│   │   ├── facade/
│   │   ├── model/
│   │   ├── service/
│   │   └── GymApplication.java
│   └── test/java/com/epam/training/gym/
├── pom.xml
└── README.md
```

## Getting Started

### Prerequisites

- JDK 21
- Apache Maven

### Build the Project

Open a terminal in the project root directory and run:

```bash
mvn clean compile
```

### Run the Application

1. Open the project in IntelliJ IDEA.
2. Reload the Maven dependencies.
3. Open `GymApplication.java`.
4. Run the `main()` method.

Make sure the working directory is set to the project root so the application can access the external configuration and initialization files.

### Storage Configuration

The initial data file path is defined in `config/application.properties`:

```properties
gym.storage.path=data/preload-data
```

The application loads the predefined data at startup. All changes are stored in memory and are lost when the application is stopped.

## Running Tests

To execute all automated tests, run:

```bash
mvn clean test
```

To measure code coverage in IntelliJ IDEA, right-click the test directory and select **Run with Coverage**.

The project has achieved over 80% line coverage.

## Architecture

The application is organized into the following layers:

- **Model:** Domain entities and their attributes.
- **DAO:** In-memory data access and storage operations.
- **Service:** Business logic, validation, and credential generation.
- **Facade:** Unified entry point for application operations.
- **Config:** Spring configuration and storage initialization.

Spring manages component dependencies through constructor-based and setter-based injection.