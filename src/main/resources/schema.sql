-- Schema for Technology microservice
-- This script creates the technology table for R2DBC MySQL persistence

CREATE TABLE IF NOT EXISTS technology (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(90) NOT NULL
);
