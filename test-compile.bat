@echo off
echo ========================================
echo   TESTING PROJECT COMPILATION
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
echo [2/2] Compiling project...
call mvn compile -q
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ Compilation failed!
    echo Running detailed compilation to show errors...
    echo.
    call mvn compile
    pause
    exit /b 1
) else (
    echo ✅ Compilation successful!
)

echo.
echo ========================================
echo   COMPILATION TEST COMPLETE ✅
echo ========================================
echo.
echo 🎯 Project is ready to run in Eclipse!
echo.
pause
