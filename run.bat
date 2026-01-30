@echo off
REM ============================================
REM FileOrganizer Pro - Build and Run Script
REM ============================================

set JAVA_HOME=C:\Program Files\Java\jdk-25.0.2
set PATH=%JAVA_HOME%\bin;%PATH%

echo.
echo ============================================
echo   FileOrganizer Pro - Java Edition
echo ============================================
echo.

REM Check Java version
echo Checking Java installation...
java -version
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java not found at %JAVA_HOME%
    echo Please update JAVA_HOME in this script.
    pause
    exit /b 1
)

echo.
echo Compiling Java files...

REM Create output directory
if not exist "out" mkdir out

REM Compile all Java files (without JavaFX - console version)
javac -d out src\main\java\com\fileorganizer\FileCategory.java src\main\java\com\fileorganizer\FileOrganizer.java src\main\java\com\fileorganizer\Scheduler.java src\main\java\com\fileorganizer\FileOrganizerConsole.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo ============================================
echo   Running FileOrganizer Pro (Console)
echo ============================================
echo.

REM Run the application
java -cp out com.fileorganizer.FileOrganizerConsole

pause
