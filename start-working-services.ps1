# ============================================================================
# Start Working Services Script
# ============================================================================
# Starts only the successfully compiled services

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting Working Services" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Set JAVA_HOME
$javaPath = (Get-Command java).Source
$javaHome = Split-Path (Split-Path $javaPath -Parent) -Parent
$env:JAVA_HOME = $javaHome
Write-Host "JAVA_HOME set to: $env:JAVA_HOME" -ForegroundColor Green
Write-Host ""

# Get the root directory
$rootDir = $PSScriptRoot

# Define only working services
$services = @(
    @{Name = "Discovery Server"; Path = "discovery-server"; Port = 8761; Color = "Green"; Delay = 30 },
    @{Name = "Auth Service"; Path = "auth-service"; Port = 8081; Color = "Blue"; Delay = 10 },
    @{Name = "Client Service"; Path = "client-service"; Port = 8084; Color = "Magenta"; Delay = 5 }
)

# Function to start a service
function Start-Service {
    param(
        [string]$serviceName,
        [string]$servicePath,
        [int]$port,
        [string]$color
    )
    
    $fullPath = Join-Path $rootDir $servicePath
    
    if (-not (Test-Path $fullPath)) {
        Write-Host "Service directory not found: $servicePath" -ForegroundColor Red
        return $false
    }
    
    $mvnwCmd = Join-Path $fullPath "mvnw.cmd"
    if (-not (Test-Path $mvnwCmd)) {
        Write-Host "Maven wrapper not found in: $servicePath" -ForegroundColor Red
        return $false
    }
    
    Write-Host "Starting $serviceName on port $port..." -ForegroundColor $color
    
    # Start service in new window with -DskipTests
    $command = "cd '$fullPath'; `$env:JAVA_HOME='$env:JAVA_HOME'; .\mvnw.cmd spring-boot:run -DskipTests"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $command -WindowStyle Normal
    
    return $true
}

# Start services with delays
foreach ($service in $services) {
    $started = Start-Service -serviceName $service.Name -servicePath $service.Path -port $service.Port -color $service.Color
    
    if ($started) {
        Write-Host "$($service.Name) started successfully" -ForegroundColor Green
        
        if ($service.Delay -gt 0) {
            Write-Host "Waiting $($service.Delay) seconds..." -ForegroundColor Yellow
            Start-Sleep -Seconds $service.Delay
        }
    }
    else {
        Write-Host "Failed to start $($service.Name)" -ForegroundColor Red
    }
    
    Write-Host ""
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Working services started!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Service URLs:" -ForegroundColor Cyan
Write-Host "  Discovery Server: http://localhost:8761" -ForegroundColor White
Write-Host "  Auth Service:     http://localhost:8081" -ForegroundColor White
Write-Host "  Client Service:   http://localhost:8084" -ForegroundColor White
Write-Host ""
Write-Host "Note: Event, Reservation, and API Gateway services" -ForegroundColor Yellow
Write-Host "      have compilation issues and were not started." -ForegroundColor Yellow
Write-Host ""
Write-Host "Press any key to exit this window..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
