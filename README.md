# Gym CRM System

## Overview

Gym CRM System is a Java REST API built with Spring MVC to manage trainees, trainers, and training sessions.

The project implements a layered architecture using Spring Dependency Injection (DI) and Inversion of Control (IoC). Data is stored in a PostgreSQL database using Hibernate and Jakarta Persistence (JPA).

## Technologies

- Java 23
- Spring Framework (Spring Core, Spring ORM, Spring MVC)
- Apache Tomcat (embedded)
- Hibernate ORM
- Jakarta Persistence (JPA)
- Jakarta Bean Validation (Hibernate Validator)
- Jackson
- PostgreSQL
- Swagger / OpenAPI (springdoc-openapi)
- Maven
- SLF4J
- Logback
- JUnit 5
- Mockito
- Spring MockMvc
- Testcontainers
- JaCoCo

## Project Structure

```text
GymCRMSystem/
├── config/
│   ├── application.properties
│   └── application.properties.example
├── database/
│   ├── schema.sql
│   └── data.sql
├── src/
│   ├── main/java/com/epam/training/gym/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dao/
│   │   ├── dto/
│   │   ├── exception/
│   │   ├── facade/
│   │   ├── interceptor/
│   │   ├── mapper/
│   │   ├── model/
│   │   ├── service/
│   │   └── GymApplication.java
│   └── test/java/
│       ├── config/
│       ├── controller/
│       ├── dao/
│       └── service/
├── pom.xml
└── README.md
```

## Getting Started

### Prerequisites

- JDK 23
- Apache Maven
- PostgreSQL
- Docker (required for persistence tests)

### Build the Project

Open a terminal in the project root directory and run:

```bash
mvn clean compile
```

### Database Configuration

1. Create a PostgreSQL database named `gym_crm`.
2. Execute `database/schema.sql` in the database to create the tables.
3. Execute `database/data.sql` to populate the database with initial data.
4. Copy `config/application.properties.example` to `config/application.properties`.
5. Configure the database connection and Hibernate properties.

```properties
# Database configuration
db.url=jdbc:postgresql://localhost:5432/gym_crm
db.username=postgres
db.password=PASSWORD

# Hibernate configuration
hibernate.hbm2ddl.auto=validate
hibernate.show_sql=false
hibernate.format_sql=false
```

All changes are persisted in PostgreSQL and remain available after the application is stopped.

### Run the Application

1. Open the project in IntelliJ IDEA.
2. Reload the Maven dependencies.
3. Make sure PostgreSQL is running and the database is configured.
4. Open `GymApplication.java`.
5. Run the `main()` method.

Make sure the working directory is set to the project root so the application can access the external configuration file.

The application starts an embedded Tomcat server on `localhost:8080` using Spring MVC. The REST API base URL is:

```text
http://localhost:8080/api/v1
```

## REST API

### Authentication

All API endpoints require HTTP Basic Authentication except trainee and trainer registration. Credentials must be provided in the `Authorization` header for each protected request. Login validates the credentials without creating a persistent session.

In Postman, select **Authorization > Basic Auth** and enter the username and current password. Use `Content-Type: application/json` for requests with a JSON body. The local HTTP server is intended for development; use HTTPS when transmitting credentials in a deployed environment.

### Endpoints

All paths below are relative to `/api/v1`.

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/trainees` | Register a trainee |
| POST | `/trainers` | Register a trainer |
| GET | `/auth/login` | Validate user credentials |
| PUT | `/users/{username}/password` | Change user password |
| GET | `/trainees/{username}` | Get trainee profile |
| PUT | `/trainees/{username}` | Update trainee profile |
| DELETE | `/trainees/{username}` | Delete trainee profile and related trainings |
| GET | `/trainers/{username}` | Get trainer profile |
| PUT | `/trainers/{username}` | Update trainer profile |
| GET | `/trainees/{username}/available-trainers` | Get active trainers not assigned to the trainee |
| PUT | `/trainees/{username}/trainers` | Replace the trainee's trainer list |
| GET | `/trainees/{username}/trainings` | Get trainee trainings by optional criteria |
| GET | `/trainers/{username}/trainings` | Get trainer trainings by optional criteria |
| POST | `/trainings` | Add a training |
| PATCH | `/trainees/{username}/status` | Set trainee active status |
| PATCH | `/trainers/{username}/status` | Set trainer active status |
| GET | `/training-types` | Get all training types |


### API Documentation

REST controllers are documented using Swagger/OpenAPI annotations. The springdoc configuration provides the following documentation URLs when the application is running:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI definition: `http://localhost:8080/v3/api-docs`

## Logging

The application uses SLF4J. Logging is configured in `src/main/resources/logback.xml`.

The following logging levels are used:

- **DEBUG:** Request metadata, persistence operations, and internal implementation details.
- **INFO:** Successful REST requests, business operations, and infrastructure initialization.
- **WARN:** Validation failures and rejected operations.
- **ERROR:** Technical failures and server errors.

## Running Tests

The project includes unit tests using JUnit 5 and Mockito, REST controller tests using MockMvc, and persistence integration tests using Testcontainers.

### All Tests

To execute all automated tests, make sure Docker is running and execute:

```bash
mvn clean test
```

### Unit Tests

To execute only unit tests without starting Docker:

```bash
mvn clean test "-DexcludedGroups=persistence"
```

### Persistence Tests

Persistence tests use Testcontainers to automatically start a temporary PostgreSQL 17 container and initialize the database schema.

To execute only persistence tests:

1. Make sure Docker is installed and running.
2. Open a terminal in the project root directory.
3. Execute:

```bash
mvn clean test "-Dgroups=persistence"
```

No manual database configuration or initial data is required for these tests.

### Code Coverage

The project uses JaCoCo to measure code coverage and automatically generate HTML reports through Maven.

To execute all tests and generate the coverage report, make sure Docker is running and execute:

```bash
mvn clean verify
```

To generate coverage using only unit tests:

```bash
mvn clean verify "-DexcludedGroups=persistence"
```

To generate coverage using only persistence tests:

```bash
mvn clean verify "-Dgroups=persistence"
```

The coverage report is available at:

```text
target/site/jacoco/index.html
```

Coverage can also be measured directly in IntelliJ IDEA by right-clicking the test directory and selecting **Run with Coverage**.

## Architecture

The application is organized into the following layers and supporting components:

- **Model:** Domain entities, attributes, and JPA relationships.
- **DAO:** Database access and persistence operations using Hibernate and JPA.
- **Service:** Business logic, validation, authentication, credential generation, and transaction management.
- **Facade:** Unified entry point for application operations.
- **Controller:** REST endpoints, request handling, and HTTP responses.
- **DTO:** Request and response models for the API boundary.
- **Mapper:** Conversion of domain entities to response DTOs.
- **Interceptor:** HTTP authentication and request logging.
- **Exception:** Centralized REST error handling.
- **Config:** Spring MVC, OpenAPI, database connection, and persistence configuration.
