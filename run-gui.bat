@echo off
REM ============================================
REM FileOrganizer Pro - Run with Maven
REM ============================================

REM Set Java and Maven paths
set JAVA_HOME=C:\Program Files\Java\jdk-25.0.2
set MAVEN_HOME=C:\Tools\apache-maven-3.9.6
set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%

echo.
echo ============================================
echo   FileOrganizer Pro - JavaFX Edition
echo ============================================
echo.

cd /d "%~dp0"

echo Checking Java...
java -version
echo.
echo Checking Maven...
mvn -version
echo.

echo Starting JavaFX GUI...
echo.
mvn clean javafx:run

pause
