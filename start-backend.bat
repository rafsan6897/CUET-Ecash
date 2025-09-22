@echo off
echo Starting CUET eCash Backend Server...
echo.
echo Make sure MySQL is running and CUET_E_CASH database exists!
echo.
cd ecash
echo Running Maven Spring Boot application...
mvn spring-boot:run
pause
