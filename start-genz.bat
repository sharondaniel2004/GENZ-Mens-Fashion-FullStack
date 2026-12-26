@echo off
title GENZ Full-Stack Launcher
echo ========================================================
echo   GENZ Men's Fashion ^& Custom Stitching — Local Launcher
echo ========================================================
echo.
echo [1/2] Starting Spring Boot backend on http://localhost:8080 ...
start "GENZ Backend (Spring Boot)" cmd /k "cd /d %~dp0backend && mvnw.cmd spring-boot:run"

echo [2/2] Starting Vite frontend on http://localhost:5173 ...
start "GENZ Frontend (Vite)" cmd /k "cd /d %~dp0frontend && if not exist node_modules (npm install) && npm run dev"

echo.
echo Both services are launching in separate windows:
echo   Frontend : http://localhost:5173
echo   Backend  : http://localhost:8080
echo   Swagger  : http://localhost:8080/swagger-ui/index.html
echo   Admin    : http://localhost:5173/#admin
echo.
pause
