@echo off
echo ==================================================
echo Starting SkyStream Flight Booking System...
echo ==================================================

java -cp "bin;lib/*" com.flightbooking.Main

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Application terminated unexpectedly or crashed.
    pause
    exit /b %errorlevel%
)
