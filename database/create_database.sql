-- Execute in MySQL Workbench before starting the mysql profile.
CREATE DATABASE IF NOT EXISTS chargefinder_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE chargefinder_db;
-- Spring Boot creates the nine entity tables via Hibernate on first launch.
-- View the created tables after starting the backend:
SHOW TABLES;
