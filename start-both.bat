@echo off
echo Starting SpinGo Application (Frontend + Backend)...
echo.
echo This will start both the backend API and frontend in separate windows.
echo.
echo Backend: http://localhost:8082
echo Frontend: file:///%CD%/frontend/index.html
echo.
echo Starting Backend...
start "SpinGo Backend" cmd /k "cd backend && mvn spring-boot:run"
echo.
echo Waiting 10 seconds for backend to start...
timeout /t 10 /nobreak > nul
echo.
echo Starting Frontend...
start "" "frontend\index.html"
echo.
echo Both components started!
echo.
echo Backend API: http://localhost:8082/api/health
echo Frontend: Check your browser
echo.
pause
