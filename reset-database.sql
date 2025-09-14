-- Reset database script for bike rental application
-- This script will drop and recreate the database to fix migration issues

-- Drop the database if it exists
DROP DATABASE IF EXISTS bike_rental;

-- Create the database
CREATE DATABASE bike_rental CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create user if it doesn't exist and grant privileges
CREATE USER IF NOT EXISTS 'bikeuser'@'localhost' IDENTIFIED BY 'bikepass';
GRANT ALL PRIVILEGES ON bike_rental.* TO 'bikeuser'@'localhost';
FLUSH PRIVILEGES;

-- Show success message
SELECT 'Database bike_rental has been reset successfully!' AS Status;
