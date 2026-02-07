# ============================================================================
# Set JAVA_HOME and Recompile Script
# ============================================================================
# This script sets JAVA_HOME to Java 22 and recompiles all services

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Setting JAVA_HOME and Recompiling" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Find Java 22 installation
$javaPath = (Get-Command java).Source
$javaHome = Split-Path (Split-Path $javaPath -Parent) -Parent

Write-Host "Detected Java Home: $javaHome" -ForegroundColor Yellow
$env:JAVA_HOME = $javaHome

Write-Host "JAVA_HOME set to: $env:JAVA_HOME" -ForegroundColor Green
Write-Host ""

# Verify Java version
Write-Host "Java version:" -ForegroundColor Yellow
& "$env:JAVA_HOME\bin\java.exe" -version
Write-Host ""

# Get the root directory
$rootDir = $PSScriptRoot

# Define services
$services = @("discovery-server", "auth-service", "client-service", "event-service", "reservation-service", "api-gateway")

Write-Host "Cleaning and recompiling all services with JAVA_HOME=$env:JAVA_HOME..." -ForegroundColor Yellow
Write-Host ""

$successCount = 0
$failCount = 0

foreach ($service in $services) {
    $servicePath = Join-Path $rootDir $service
    
    if (Test-Path $servicePath) {
        Write-Host "Processing $service..." -ForegroundColor Cyan
        
        # Change to service directory
        Set-Location $servicePath
        
        # Clean and compile
        Write-Host "  Cleaning and compiling..." -ForegroundColor Gray
        $output = & .\mvnw.cmd clean compile -DskipTests 2>&1
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "  $service - SUCCESS" -ForegroundColor Green
            $successCount++
        }
        else {
            Write-Host "  $service - FAILED" -ForegroundColor Red
            Write-Host "  Error: $($output | Select-String 'ERROR' | Select-Object -First 1)" -ForegroundColor Red
            $failCount++
        }
        
        Write-Host ""
    }
    else {
        Write-Host "  $service - NOT FOUND" -ForegroundColor Red
        $failCount++
        Write-Host ""
    }
}

# Return to root directory
Set-Location $rootDir

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Compilation Summary" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Success: $successCount" -ForegroundColor Green
Write-Host "  Failed:  $failCount" -ForegroundColor Red
Write-Host ""

if ($failCount -eq 0) {
    Write-Host "All services compiled successfully!" -ForegroundColor Green
    Write-Host "You can now run: .\quick-start.ps1" -ForegroundColor Yellow
}
else {
    Write-Host "Some services failed to compile." -ForegroundColor Red
    Write-Host "Please check the errors above." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Press any key to exit..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
