@echo off
echo ========================================
echo Compiling Expense Tracker...
echo ========================================

cd /d "%~dp0"

javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin src/*.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo Compilation successful!
    echo ========================================
    echo.
    echo To run the application, use: run.bat
) else (
    echo.
    echo ========================================
    echo Compilation failed!
    echo ========================================
)

pause
