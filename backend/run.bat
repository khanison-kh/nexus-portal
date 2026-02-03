@echo off
setlocal

echo Checking Java version...
java -version

echo.
echo Starting Backend...
echo NOTE: Ensure you are using Java 21 to avoid Lombok issues.
echo If needed, set JAVA_HOME to your Java 21 installation before running this script.
echo.

call mvnw.cmd spring-boot:run

if %errorlevel% neq 0 (
    echo.
    echo Error occurred. Press any key to exit.
    pause
)
