@echo off
chcp 65001 >nul
REM Levanta los 2 microservicios, cada uno en su propia ventana.
REM Requisito: MySQL encendido (XAMPP/Laragon), usuario root sin contraseña.
cd /d "%~dp0"
REM Cierra versiones anteriores que sigan usando los puertos 8081 y 8082
for %%P in (8081 8082) do (
  for /f "tokens=5" %%p in ('netstat -ano ^| findstr ":%%P " ^| findstr "LISTENING"') do taskkill /F /PID %%p >nul 2>&1
)
start "ms-usuarios (8081)" cmd /k "cd /d %~dp0ms-usuarios && mvnw.cmd spring-boot:run"
start "ms-evaluaciones (8082)" cmd /k "cd /d %~dp0ms-evaluaciones && mvnw.cmd spring-boot:run"
echo.
echo Microservicios iniciandose en dos ventanas nuevas.
echo   Usuarios:     http://localhost:8081/swagger-ui.html
echo   Evaluaciones: http://localhost:8082/swagger-ui.html
