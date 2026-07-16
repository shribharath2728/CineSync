@echo off
echo =====================================================
echo    CineSync Spring Boot Build System
echo =====================================================
echo [1/2] Compiling Spring Boot application...
call mvn clean compile
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Spring Boot compilation FAILED.
    pause
    exit /b %ERRORLEVEL%
)
echo [2/2] Build Successful.
pause
