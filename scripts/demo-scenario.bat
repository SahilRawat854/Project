@echo off
REM Bike Rental API Demo Script for Windows
REM This script demonstrates the complete booking flow

set BASE_URL=http://localhost:8080
set API_BASE=%BASE_URL%/api

echo === Bike Rental API Demo Script ===
echo Base URL: %BASE_URL%
echo.

echo --- 1. ADMIN LOGIN ---
curl -s -X POST -H "Content-Type: application/json" -d "{\"email\": \"admin@bikerental.com\", \"password\": \"admin123\"}" "%API_BASE%/auth/login"
echo.
echo.

echo --- 2. USER REGISTRATION ---
curl -s -X POST -H "Content-Type: application/json" -d "{\"email\": \"demo.user@example.com\", \"phone\": \"+1234567890\", \"password\": \"DemoUser123!\", \"fullName\": \"Demo User\", \"dateOfBirth\": \"1990-05-15\", \"address\": \"123 Demo Street, Demo City, DC 12345\"}" "%API_BASE%/auth/register"
echo.
echo.

echo --- 3. USER LOGIN ---
curl -s -X POST -H "Content-Type: application/json" -d "{\"email\": \"demo.user@example.com\", \"password\": \"DemoUser123!\"}" "%API_BASE%/auth/login"
echo.
echo.

echo --- 4. GET AVAILABLE BIKES ---
curl -s -X GET "%API_BASE%/bikes?available=true&page=0&size=10"
echo.
echo.

echo --- 5. GET PRICING ESTIMATE ---
curl -s -X POST -H "Content-Type: application/json" -d "{\"bikeId\": 1, \"type\": \"HOURLY\", \"startTime\": \"2024-03-15T10:00:00\", \"endTime\": \"2024-03-15T18:00:00\", \"helmetIncluded\": true, \"navigationDeviceIncluded\": true, \"insuranceIncluded\": true}" "%API_BASE%/bookings/estimate"
echo.
echo.

echo --- 6. DEMO COMPLETED ---
echo.
echo Next Steps:
echo - Use the admin token to verify the user
echo - Create a booking with the user token
echo - Test payment flow with Stripe
echo - Submit telemetry data for real-time tracking
echo.
echo WebSocket Endpoint: ws://localhost:8080/ws
echo Admin Dashboard: http://localhost:8080/admin
echo API Documentation: http://localhost:8080/swagger-ui.html
echo.
pause
