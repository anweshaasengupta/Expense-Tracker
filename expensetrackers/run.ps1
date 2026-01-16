# PowerShell script to run Expense Tracker
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Running Expense Tracker..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Change to script directory
Set-Location $PSScriptRoot

# Run the application
java -cp "lib/mysql-connector-j-8.0.33.jar;src" App

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Application closed" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
