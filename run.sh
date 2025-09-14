#!/bin/bash

echo "Starting Bike Rental Application..."
echo

echo "IMPORTANT: Make sure MySQL is running!"
echo "Default database: bike_rental"
echo "Default user: root / password"
echo

echo "Creating uploads directory..."
mkdir -p uploads

echo
echo "Setting environment variables..."
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=bike_rental
export DB_USERNAME=root
export DB_PASSWORD=password

echo
echo "Running Maven Spring Boot application..."
echo "Access the application at: http://localhost:8080"
echo

mvn spring-boot:run

echo
echo "Application stopped."
