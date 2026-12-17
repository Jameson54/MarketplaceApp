@echo off
title Marketplace Backend

set "BACKEND_DIR=%~dp0"
if "%BACKEND_DIR:~-1%"=="\" set "BACKEND_DIR=%BACKEND_DIR:~0,-1%"
set "JAR=%BACKEND_DIR%\build\libs\backend-0.0.1-SNAPSHOT.jar"

cd /d "%BACKEND_DIR%" || goto :fail

if exist "%BACKEND_DIR%\.env" (
    for /f "usebackq eol=# tokens=1,* delims==" %%a in ("%BACKEND_DIR%\.env") do (
        if not "%%~a"=="" set "%%~a=%%~b"
    )
)

if not defined DB_URL (
    echo DB_URL is not set. Create backend\.env from .env.example or set environment variables.
    goto :fail
)
if not defined DB_USERNAME (
    echo DB_USERNAME is not set. Create backend\.env from .env.example or set environment variables.
    goto :fail
)
if not defined DB_PASSWORD (
    echo DB_PASSWORD is not set. Create backend\.env from .env.example or set environment variables.
    goto :fail
)

echo [1/3] Checking port 8080...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080" ^| findstr LISTENING') do (
    echo Freeing port 8080, PID %%a
    taskkill /PID %%a /F >nul 2>&1
)

echo [2/3] Building backend JAR...
call gradlew.bat bootJar --console=plain
if errorlevel 1 goto :fail

echo [3/3] Starting Spring Boot on port 8080
echo Wait for "Started BackendApplicationKt" message, then run the Android app.
echo Close this window to stop the backend.
java -jar "%JAR%"
exit /b 0

:fail
echo BACKEND START FAILED. See output above.
pause
exit /b 1
