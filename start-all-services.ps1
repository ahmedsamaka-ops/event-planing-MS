# ============================================================================
# Start All Microservices Script
# ============================================================================
# This script starts all microservices in the correct order using Maven wrapper
# Each service runs in a separate PowerShell window

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting Event Management System" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Set JAVA_HOME to Java 22
$javaPath = (Get-Command java).Source
$javaHome = Split-Path (Split-Path $javaPath -Parent) -Parent
$env:JAVA_HOME = $javaHome
Write-Host "JAVA_HOME set to: $env:JAVA_HOME" -ForegroundColor Green
Write-Host ""

# Get the root directory
$rootDir = $PSScriptRoot

# Check and Start Infrastructure
$infraScript = Join-Path $rootDir "start-infra.ps1"
if (Test-Path $infraScript) {
    Write-Host "Checking infrastructure..." -ForegroundColor Cyan
    # Check if postgres AND loki are running
    $postgresRunning = docker ps --format "{{.Names}}" | Select-String "postgres-gestion-events"
    $lokiRunning = docker ps --format "{{.Names}}" | Select-String "loki"
    
    if (-not $postgresRunning -or -not $lokiRunning) {
        Write-Host "Infrastructure (Postgres or Loki) not running. Starting..." -ForegroundColor Yellow
        Invoke-Expression "& '$infraScript'"
        if ($LASTEXITCODE -ne 0) {
            Write-Host "❌ Failed to start infrastructure. Exiting." -ForegroundColor Red
            exit $LASTEXITCODE
        }
    }
    else {
        Write-Host "✅ Infrastructure is already running." -ForegroundColor Green
    }
}
else {
    Write-Host "⚠️ start-infra.ps1 not found. Ensure database is running manually." -ForegroundColor Yellow
}

Write-Host ""

# Define services in startup order
$services = @(
    @{Name = "Discovery Server"; Path = "discovery-server"; Port = 8761; Color = "Green"; Type = "maven" },
    @{Name = "Auth Service"; Path = "auth-service"; Port = 8081; Color = "Blue"; Type = "maven" },
    @{Name = "Client Service"; Path = "client-service"; Port = 8084; Color = "Magenta"; Type = "maven" },
    @{Name = "Event Service"; Path = "event-service"; Port = 8082; Color = "Yellow"; Type = "maven" },
    @{Name = "Reservation Service"; Path = "reservation-service"; Port = 8083; Color = "Cyan"; Type = "maven" },
    @{Name = "API Gateway"; Path = "api-gateway"; Port = 8080; Color = "Red"; Type = "maven" },
    @{Name = "Frontend"; Path = "frontend"; Port = 5173; Color = "White"; Type = "npm" }
)

# Function to check if Maven wrapper exists
function Test-MavenWrapper {
    param($servicePath)
    $mvnwCmd = Join-Path $servicePath "mvnw.cmd"
    return Test-Path $mvnwCmd
}

# Function to start a service
function Start-Service {
    param(
        [string]$serviceName,
        [string]$servicePath,
        [int]$port,
        [string]$color,
        [string]$type = "maven"
    )
    
    $fullPath = Join-Path $rootDir $servicePath
    
    if (-not (Test-Path $fullPath)) {
        Write-Host "❌ Service directory not found: $servicePath" -ForegroundColor Red
        return $false
    }
    
    if ($type -eq "maven") {
        if (-not (Test-MavenWrapper $fullPath)) {
            Write-Host "❌ Maven wrapper not found in: $servicePath" -ForegroundColor Red
            return $false
        }
        
        Write-Host "Starting $serviceName on port $port..." -ForegroundColor $color
        $command = "cd '$fullPath'; .\mvnw.cmd spring-boot:run"
        Start-Process powershell -ArgumentList "-NoExit", "-Command", $command -WindowStyle Normal
    }
    elseif ($type -eq "npm") {
        $packageJson = Join-Path $fullPath "package.json"
        if (-not (Test-Path $packageJson)) {
            Write-Host "❌ package.json not found in: $servicePath" -ForegroundColor Red
            return $false
        }
        
        Write-Host "Starting $serviceName on port $port..." -ForegroundColor $color
        $command = "cd '$fullPath'; npm run dev"
        Start-Process powershell -ArgumentList "-NoExit", "-Command", $command -WindowStyle Normal
    }
    
    return $true
}

# Start services with delays
foreach ($service in $services) {
    $started = Start-Service -serviceName $service.Name -servicePath $service.Path -port $service.Port -color $service.Color -type $service.Type
    
    if ($started) {
        Write-Host "$($service.Name) started successfully" -ForegroundColor Green
        
        # Wait longer for Discovery Server to fully start
        if ($service.Name -eq "Discovery Server") {
            Write-Host "Waiting 30 seconds for Discovery Server to initialize..." -ForegroundColor Yellow
            Start-Sleep -Seconds 30
        }
        else {
            Write-Host "Waiting 10 seconds before starting next service..." -ForegroundColor Yellow
            Start-Sleep -Seconds 10
        }
    }
    else {
        Write-Host "❌ Failed to start $($service.Name)" -ForegroundColor Red
    }
    
    Write-Host ""
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "All services started!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Service URLs:" -ForegroundColor Cyan
Write-Host "  Discovery Server: http://localhost:8761" -ForegroundColor White
Write-Host "  API Gateway:      http://localhost:8080" -ForegroundColor White
Write-Host "  Auth Service:     http://localhost:8081" -ForegroundColor White
Write-Host "  Event Service:    http://localhost:8082" -ForegroundColor White
Write-Host "  Reservation:      http://localhost:8083" -ForegroundColor White
Write-Host "  Client Service:   http://localhost:8084" -ForegroundColor White
Write-Host "  Frontend:         http://localhost:5173" -ForegroundColor White
Write-Host ""
Write-Host "Press any key to exit this window..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
