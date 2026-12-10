CREATE DATABASE gym_crm;

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE training_types (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE trainees (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    date_of_birth DATE,
    address VARCHAR(255),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id)
);

CREATE TABLE trainers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    specialization_id UUID NOT NULL REFERENCES training_types(id),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id)
);

CREATE TABLE trainings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    trainee_id UUID NOT NULL REFERENCES trainees(id),
    trainer_id UUID NOT NULL REFERENCES trainers(id),
    training_name VARCHAR(255) NOT NULL,
    training_type_id UUID NOT NULL REFERENCES training_types(id),
    training_date TIMESTAMP NOT NULL,
    training_duration INTEGER NOT NULL CHECK (training_duration > 0)
);

CREATE TABLE trainee_trainers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    trainee_id UUID NOT NULL REFERENCES trainees(id),
    trainer_id UUID NOT NULL REFERENCES trainers(id),
    UNIQUE (trainee_id, trainer_id)
);
