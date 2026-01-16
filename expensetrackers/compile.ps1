# PowerShell script to compile Expense Tracker
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Compiling Expense Tracker..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Change to script directory
Set-Location $PSScriptRoot

# Compile all Java files
javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin src/*.java

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "Compilation successful!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "To run the application, use: .\run.ps1" -ForegroundColor Yellow
} else {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Red
    Write-Host "Compilation failed!" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Red
}
