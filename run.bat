@echo off
echo Starting Bike Rental Application...
echo.

echo IMPORTANT: Make sure MySQL is running!
echo Default database: bike_rental
echo Default user: root / password
echo.

echo Creating uploads directory...
if not exist "uploads" mkdir uploads

echo.
echo Setting environment variables...
set DB_HOST=localhost
set DB_PORT=3306
set DB_NAME=bike_rental
set DB_USERNAME=root
set DB_PASSWORD=password

echo.
echo Running Maven Spring Boot application...
echo Access the application at: http://localhost:8080
echo.

mvn spring-boot:run

echo.
echo Application stopped.
pause
