@echo off
echo Starting SpinGo Backend API...
echo.
echo Backend will be available at: http://localhost:8082
echo API Health Check: http://localhost:8082/api/health
echo.
echo Make sure MySQL is running before starting the backend!
echo.
cd backend
mvn spring-boot:run
pause
