@echo off
echo ========================================
echo Running Expense Tracker...
echo ========================================
echo.

cd /d "%~dp0"

java -cp "lib/mysql-connector-j-8.0.33.jar;src" App

pause
