-- MySQL Setup Script for Bike Rental Application
-- Run this script to setup the database and user

-- Create database
CREATE DATABASE IF NOT EXISTS bike_rental;

-- Create user (optional - you can use root if preferred)
CREATE USER IF NOT EXISTS 'bikeuser'@'localhost' IDENTIFIED BY 'bikepass';
GRANT ALL PRIVILEGES ON bike_rental.* TO 'bikeuser'@'localhost';

-- If you want to use this user, update application.yml:
-- spring.datasource.username=bikeuser
-- spring.datasource.password=bikepass

FLUSH PRIVILEGES;

-- Show databases

SHOW DATABASES;

-- Use the database
USE bike_rental;

-- The application will automatically create tables using Flyway migrations
-- when it starts for the first time.
