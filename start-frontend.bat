@echo off
echo Starting SpinGo Frontend...
echo.
echo Opening frontend in default browser...
echo Frontend will be available at: file:///%CD%/frontend/index.html
echo.
echo Note: For full functionality, make sure the backend is running on port 8082
echo.
start "" "frontend\index.html"
echo.
echo Frontend started! Check your browser.
echo.
pause
