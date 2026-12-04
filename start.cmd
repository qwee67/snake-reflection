@echo off
setlocal
cd /d "%~dp0"
set "APP_JAR=snake-reflection-1.0.jar"
if not exist "%APP_JAR%" set "APP_JAR=build\libs\snake-reflection-1.0.jar"
if not exist "%APP_JAR%" (
    echo Build the project with gradlew.bat build first.
    pause
    exit /b 1
)
if exist "runtime\bin\javaw.exe" (
    start "" "runtime\bin\javaw.exe" -jar "%APP_JAR%"
    exit /b
)
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javaw.exe" (
    start "" "%JAVA_HOME%\bin\javaw.exe" -jar "%APP_JAR%"
    exit /b
)
where javaw.exe >nul 2>nul
if errorlevel 1 (
    echo Install JDK 16 or set JAVA_HOME to its installation folder.
    pause
    exit /b 1
)
start "" javaw.exe -jar "%APP_JAR%"
