-- Create the MySQL database for the dev profile.
-- Run this once before starting Spring Boot with --spring.profiles.active=dev.

CREATE DATABASE IF NOT EXISTS handmade_qr
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- Optional: check that the database exists.
SHOW DATABASES LIKE 'handmade_qr';
