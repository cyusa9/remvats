@echo off
setlocal enabledelayedexpansion

echo ==========================================================
echo    REMVATS — Rwanda Realty Hub Quick Start
echo ==========================================================
echo.

:: 1. Start Docker Infrastructure
echo [1/3] Starting Server Infrastructure (Docker)...
cd docker
docker-compose up -d --build
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Docker failed to start. Make sure Docker Desktop is running.
    pause
    exit /b %ERRORLEVEL%
)
cd ..

echo.
echo [2/3] Waiting for Services to be healthy (approx 15s)...
timeout /t 15 /nobreak > nul

:: 2. Launch Client
echo.
echo [3/3] Launching REMVATS Client Application...
cd RealEstateClient28054
start /b mvn exec:java -Dexec.mainClass="rw.ac.auca.realestate.client.LoginFrame"

echo.
echo ==========================================================
echo    SYSTEM RUNNING
echo    - Server: Containerized (Docker)
echo    - DB: MySQL (Docker)
echo    - Client: Running locally
echo ==========================================================
echo.
echo Keep this window open or press any key to shutdown the server...
pause

echo.
echo [SHUTDOWN] Stopping Docker containers...
cd ../docker
docker-compose down
echo Done.
pause
