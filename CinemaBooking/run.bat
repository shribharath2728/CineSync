@echo off
title CineWave - Premium Cinema Booking
set JAVA_HOME=C:\Program Files\Java\jdk-21
set JAVA_EXE="%JAVA_HOME%\bin\java.exe"
set JAVAC_EXE="%JAVA_HOME%\bin\javac.exe"

set LIBS=lib\mysql-connector-java.jar;lib\gson.jar

:: Check if lib exists
if not exist "lib\mysql-connector-java.jar" (
    echo [ERROR] MySQL library not found. Please run build_and_init.bat first.
    pause
    exit /b 1
)

echo [0/2] Cleaning up ghost processes...
wmic process where "name='java.exe' and commandline like '%%Main%%'" call terminate >nul 2>&1

echo.
echo =====================================================
echo    CineWave Premium Cinema Booking (Web Interface)
echo =====================================================
echo.

echo [1/3] Compiling latest changes...
if not exist bin mkdir bin
%JAVAC_EXE% -encoding UTF-8 -cp "%LIBS%" -d bin src\db\*.java src\models\*.java src\web\*.java src\Main.java
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed.
    pause
    exit /b 1
)

echo [2/2] Starting Java Backend...
%JAVA_EXE% -cp "bin;%LIBS%" Main
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Application failed with code %errorlevel%.
    pause
)
