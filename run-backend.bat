@echo off
setlocal enabledelayedexpansion
echo ===================================================================
echo Starting AI Customer Support & Ticket Intelligence Backend...
echo ===================================================================

set "JAVA_HOME=C:\Users\Rithanya S\.jdks\jdk-17.0.12+7"
set "PATH=%JAVA_HOME%\bin;C:\Users\Rithanya S\.tools\apache-maven-3.9.6\bin;%PATH%"

cd /d "%~dp0"

REM Load environment variables from .env if present
if exist "%~dp0.env" (
    echo Loading environment variables from .env...
    for /f "usebackq tokens=1,* delims==" %%A in ("%~dp0.env") do (
        set "line=%%A"
        if not "!line:~0,1!"=="#" (
            if not "%%A"=="" (
                set "%%A=%%B"
            )
        )
    )
)

cd /d "%~dp0backend"

echo Using Java:
"%JAVA_HOME%\bin\java.exe" -version

echo.
if /i "%1"=="h2" (
    echo Launching Spring Boot with H2 in-memory profile...
    call mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
) else (
    echo Launching Spring Boot with MySQL persistent database...
    echo (Database: ticket_system on localhost:3306)
    echo.
    call mvn spring-boot:run
)

pause
