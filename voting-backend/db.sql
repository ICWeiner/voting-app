-- Reference snapshot of the database schema.
-- SUPERSEDED: the source of truth for the schema is now Flyway —
-- see src/main/resources/db/migration/ (ADR-0011). This file is kept only
-- as a quick human-readable overview; it may lag behind the migrations.
--
-- Note: in normal development Flyway applies the migrations on startup.

CREATE DATABASE joker;

-- Drop tables

DROP TABLE IF EXISTS Vote CASCADE;
DROP TABLE IF EXISTS ContestContestant CASCADE;
DROP TABLE IF EXISTS Contest CASCADE;
DROP TABLE IF EXISTS Contestant CASCADE;
DROP TABLE IF EXISTS Users CASCADE;

-- Drop ENUM types

DROP TYPE IF EXISTS user_role CASCADE;
DROP TYPE IF EXISTS studies_type CASCADE;

-- ENUM types

CREATE TYPE user_role AS ENUM ('USER', 'ADMIN');
CREATE TYPE studies_type AS ENUM ('NONE', 'PRIMARY', 'SECONDARY', 'BACHELOR', 'MASTER', 'PHD');

-- Tables

CREATE TABLE Users (
    userId SERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    passwordHash VARCHAR(250) NOT NULL,
    role user_role NOT NULL DEFAULT 'USER'
);

CREATE TABLE Contestant (
    contestantId SERIAL PRIMARY KEY,
    contestantName VARCHAR(100),
    profession VARCHAR(100),
    age INT,
    studies studies_type,
    notes TEXT
);

CREATE TABLE Contest (
    contestId SERIAL PRIMARY KEY,
    title VARCHAR(250),
    description TEXT,
    startDateTime TIMESTAMP,
    endDateTime TIMESTAMP,
    -- NULL until an admin publishes the result of the episode
    prize INT
);

CREATE TABLE ContestContestant (
    contestId INT NOT NULL REFERENCES Contest(contestId),
    contestantId INT NOT NULL REFERENCES Contestant(contestantId),
    isSuperJoker BOOLEAN NOT NULL,
    PRIMARY KEY (contestId, contestantId)
);

CREATE TABLE Vote (
    voteId SERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    contestId INT NOT NULL REFERENCES Contest(contestId),
    -- the prize value the user predicts the team will win (on the ladder)
    prize INT NOT NULL,
    date DATE NOT NULL,
    -- one bet per user per contest
    CONSTRAINT uk_vote_username_contest UNIQUE (username, contestId)
);
