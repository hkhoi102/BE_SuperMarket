@echo off
echo Starting Smart Retail Backend Services...

echo.
echo Starting Discovery Server on port 8761...
start "Discovery Server" cmd /k "cd discovery-server && mvn spring-boot:run"

timeout /t 15 /nobreak > nul

echo.
echo Starting User Service on port 8082...
start "User Service" cmd /k "cd user-service && mvn spring-boot:run"

timeout /t 10 /nobreak > nul

echo.
echo Starting Auth Service on port 8081...
start "Auth Service" cmd /k "cd service-auth && mvn spring-boot:run"

timeout /t 10 /nobreak > nul

echo.
echo Starting API Gateway on port 8085...
start "API Gateway" cmd /k "cd api-gateway && mvn spring-boot:run"

echo.
echo All services are starting...
echo Please wait for all services to fully start before testing the mobile app.
echo.
echo Services:
echo - Discovery Server: http://localhost:8761
echo - User Service: http://localhost:8082
echo - Auth Service: http://localhost:8081
echo - API Gateway: http://localhost:8085
echo.
echo Mobile app should connect to: http://localhost:8085
echo.
pause
