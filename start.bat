@echo off
REM School Management System - Admin User Initialization Script (Windows)
REM This script initializes the system and starts the application

setlocal enabledelayedexpansion

echo =========================================
echo School Management System - Admin Setup
echo =========================================
echo.

REM Check if data directory exists
if not exist "data" (
    echo Creating /data directory...
    mkdir data
)

REM Check if users.dat exists
if not exist "data\users.dat" (
    echo First-time setup detected - initializing system...
    echo.
    echo Default Admin Credentials:
    echo   Username: admin
    echo   Password: admin123
    echo.
    echo IMPORTANT: Change password after first login!
    echo.
)

echo.
echo Starting application...
echo Application will be available at: http://localhost:8080/sms/
echo.
echo Press Ctrl+C to stop the application
echo.

REM Start the application
mvn tomcat7:run-war

pause
