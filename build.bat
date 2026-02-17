@echo off
REM Ocean View Reservation System - Build Script for Windows

setlocal enabledelayedexpansion

echo.
echo ========================================
echo Ocean View Reservation System Build
echo ========================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven from: https://maven.apache.org/download.cgi
    echo Or run: choco install maven
    exit /b 1
)

REM Get Maven version
echo Maven Version:
mvn --version
echo.

REM Navigate to project root
cd /d "%~dp0"
echo Building in: %cd%

REM Clean and build
echo.
echo Step 1: Cleaning previous builds...
mvn clean

echo.
echo Step 2: Building application (skipping tests)...
mvn package -DskipTests

if %errorlevel% neq 0 (
    echo ERROR: Build failed
    exit /b 1
)

REM Find JAR file
for /f "tokens=*" %%A in ('dir /b backend\target\ocean-view-*.jar 2^>nul') do (
    set JAR_FILE=backend\target\%%A
)

if defined JAR_FILE (
    echo.
    echo ========================================
    echo BUILD SUCCESSFUL!
    echo ========================================
    echo.
    echo JAR File: %JAR_FILE%
    echo Location: %cd%\%JAR_FILE%
    echo Size: 
    for /f "usebackq" %%A in ('%JAR_FILE%') do echo %%~zA bytes
    echo.
    echo To run the application:
    echo java -jar %JAR_FILE%
    echo.
    echo With environment variables:
    echo set SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/ocean_view_db
    echo set SPRING_DATASOURCE_USERNAME=root
    echo set SPRING_DATASOURCE_PASSWORD=root
    echo set SPRING_PROFILES_ACTIVE=dev
    echo java -jar %JAR_FILE%
    echo.
) else (
    echo ERROR: JAR file not found
    exit /b 1
)

endlocal
