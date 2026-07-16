@echo off
title CineSync - BookMyShow Spring Boot Backend
echo [1/2] Cleaning up ghost Java processes...
wmic process where "name='java.exe' and commandline like '%%spring-boot%%'" call terminate >nul 2>&1

echo.
echo =====================================================
echo    CineSync Spring Boot Backend (BookMyShow Engine)
echo =====================================================
echo.

echo [2/2] Starting Spring Boot Server...
call mvn spring-boot:run
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Spring Boot application failed to start.
    pause
)
