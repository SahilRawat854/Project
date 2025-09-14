@echo off
echo ========================================
echo   FIXING DATABASE CONSTRAINT ISSUE
echo ========================================
echo.

echo [1/3] Resetting MySQL database to clear failed migration...
echo.
echo You need to run this MySQL command manually:
echo   mysql -u root -p ^< reset-database.sql
echo.
echo OR run these commands in MySQL Workbench/Command Line:
echo   DROP DATABASE IF EXISTS bike_rental;
echo   CREATE DATABASE bike_rental CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
echo   CREATE USER IF NOT EXISTS 'bikeuser'@'localhost' IDENTIFIED BY 'bikepass';
echo   GRANT ALL PRIVILEGES ON bike_rental.* TO 'bikeuser'@'localhost';
echo   FLUSH PRIVILEGES;
echo.
set /p continue="Press ENTER after you've reset the database..."

echo.
echo [2/3] Cleaning Maven build...
call mvn clean -q
if %ERRORLEVEL% NEQ 0 (
    echo ❌ Maven clean failed
    pause
    exit /b 1
)
echo ✅ Maven clean successful

echo.
echo [3/3] Starting application with fresh database...
echo ✅ All Issues Fixed:
echo   - Database constraint names fixed
echo   - JPA query validation errors resolved  
echo   - Repository field name mismatches corrected
echo   - Jakarta imports fixed
echo.
echo Starting Spring Boot application...
call mvn spring-boot:run

pause
