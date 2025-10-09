@echo off
echo ========================================
echo Filter Chain Demo - Build and Run Script
echo ========================================

echo.
echo Step 1: Cleaning and compiling the project...
call mvn clean compile
if %ERRORLEVEL% neq 0 (
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)

echo.
echo Step 2: Running the Spring Boot application...
echo Note: The application will start on http://localhost:8080
echo Press Ctrl+C to stop the application when done testing.
echo.

call mvn spring-boot:run

pause
