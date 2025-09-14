@echo off
echo ========================================
echo   TESTING APPLICATION STARTUP
echo ========================================
echo.

echo [1/2] Cleaning previous build...
call mvn clean -q
if %ERRORLEVEL% NEQ 0 (
    echo ❌ Clean failed
    pause
    exit /b 1
)
echo ✅ Clean successful

echo.
echo [2/2] Testing application startup...
echo Starting Spring Boot application...
echo (This will test if all repository queries are valid)
echo.
echo ⚠️  Press Ctrl+C to stop after successful startup
echo.
call mvn spring-boot:run

echo.
echo If the application started successfully, the query issues are fixed!
pause
