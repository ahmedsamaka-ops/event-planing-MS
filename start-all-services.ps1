# Script to start all microservices in separate PowerShell windows
# This script starts services in the correct order and waits for them to be ready

$JAVA_HOME = "C:\Program Files\Java\jdk-22"
$WorkspaceRoot = $PSScriptRoot

Write-Host "=== Starting All Microservices ===" -ForegroundColor Cyan
Write-Host "Using JAVA_HOME: $JAVA_HOME" -ForegroundColor Yellow
Write-Host ""

# Function to start a service in a new window
function Start-Service {
    param(
        [string]$ServiceName,
        [string]$ServicePath,
        [int]$Port,
        [string]$ExtraArgs = ""
    )
    
    Write-Host "Starting $ServiceName on port $Port..." -ForegroundColor Green
    
    if ($ExtraArgs) {
        $scriptBlock = @"
`$env:JAVA_HOME = '$JAVA_HOME'
Set-Location '$WorkspaceRoot'
Write-Host '=== Starting $ServiceName ===' -ForegroundColor Cyan
.\mvnw spring-boot:run -pl $ServiceName $ExtraArgs
"@
    } else {
        $scriptBlock = @"
`$env:JAVA_HOME = '$JAVA_HOME'
Set-Location '$WorkspaceRoot'
Write-Host '=== Starting $ServiceName ===' -ForegroundColor Cyan
.\mvnw spring-boot:run -pl $ServiceName
"@
    }
    
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $scriptBlock
    Start-Sleep -Seconds 2
}

# Start services in order
Write-Host "1. Starting Discovery Server (Eureka)..." -ForegroundColor Cyan
Start-Service -ServiceName "discovery-server" -ServicePath "$WorkspaceRoot\discovery-server" -Port 8761

Write-Host "   Waiting 30 seconds for Eureka to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

Write-Host "`n2. Starting API Gateway..." -ForegroundColor Cyan
Start-Service -ServiceName "api-gateway" -ServicePath "$WorkspaceRoot\api-gateway" -Port 8080

Write-Host "`n3. Starting Auth Service..." -ForegroundColor Cyan
Start-Service -ServiceName "auth-service" -ServicePath "$WorkspaceRoot\auth-service" -Port 8085

Write-Host "   Waiting 20 seconds for core services..." -ForegroundColor Yellow
Start-Sleep -Seconds 20

Write-Host "`n4. Starting Event Service..." -ForegroundColor Cyan
Start-Service -ServiceName "event-service" -ServicePath "$WorkspaceRoot\event-service" -Port 8082

Write-Host "`n5. Starting Reservation Service..." -ForegroundColor Cyan
Start-Service -ServiceName "reservation-service" -ServicePath "$WorkspaceRoot\reservation-service" -Port 8083

Write-Host "`n6. Starting Client Service..." -ForegroundColor Cyan
Start-Service -ServiceName "client-service" -ServicePath "$WorkspaceRoot\client-service" -Port 8084

Write-Host "`n=== All services are starting ===" -ForegroundColor Green
Write-Host "Services will be available at:" -ForegroundColor Yellow
Write-Host "  - Discovery Server: http://localhost:8761" -ForegroundColor White
Write-Host "  - API Gateway:      http://localhost:8080" -ForegroundColor White
Write-Host "  - Auth Service:     http://localhost:8085" -ForegroundColor White
Write-Host "  - Event Service:    http://localhost:8082" -ForegroundColor White
Write-Host "  - Reservation Svc:  http://localhost:8083" -ForegroundColor White
Write-Host "  - Client Service:   http://localhost:8084" -ForegroundColor White
Write-Host ""
Write-Host "Waiting 45 seconds for all services to complete startup..." -ForegroundColor Yellow
Start-Sleep -Seconds 45

Write-Host "`n=== All services should be ready! ===" -ForegroundColor Green
Write-Host "You can now run: .\test-auth.ps1" -ForegroundColor Cyan
Write-Host ""
Write-Host "Press any key to exit this script (services will keep running)..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
