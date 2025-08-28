@echo off
echo Starting Emergency Responder System...
echo.

REM Check if Java is available
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 11 or higher and try again
    pause
    exit /b 1
)

REM Check if Maven is available
mvn -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven and add it to your PATH
    echo Then run: mvn spring-boot:run
    pause
    exit /b 1
)

echo Maven found. Starting application...
echo.

REM Run the application using installed Maven
mvn spring-boot:run

echo.
echo Application stopped.
pause
