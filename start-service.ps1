# ============================================================================
# Start Single Service Script
# ============================================================================
# Usage: .\start-service.ps1 <service-name>
# Example: .\start-service.ps1 event-service

param(
    [Parameter(Mandatory = $true)]
    [ValidateSet("discovery-server", "auth-service", "client-service", "event-service", "reservation-service", "api-gateway")]
    [string]$ServiceName
)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting $ServiceName" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Get the root directory
$rootDir = Split-Path -Parent $PSScriptRoot
$servicePath = Join-Path $rootDir $ServiceName

# Check if service directory exists
if (-not (Test-Path $servicePath)) {
    Write-Host "❌ Service directory not found: $servicePath" -ForegroundColor Red
    exit 1
}

# Check if Maven wrapper exists
$mvnwCmd = Join-Path $servicePath "mvnw.cmd"
if (-not (Test-Path $mvnwCmd)) {
    Write-Host "❌ Maven wrapper not found in: $servicePath" -ForegroundColor Red
    exit 1
}

Write-Host "Starting $ServiceName..." -ForegroundColor Green
Write-Host "Service path: $servicePath" -ForegroundColor Gray
Write-Host ""

# Change to service directory and run Maven
Set-Location $servicePath
& .\mvnw.cmd spring-boot:run
