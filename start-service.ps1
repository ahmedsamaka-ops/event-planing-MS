# ============================================================================
# Start Single Service Script
# ============================================================================
# Usage: .\start-service.ps1 <service-name>
# Example: .\start-service.ps1 event-service

param(
    [Parameter(Mandatory = $true)]
    [ValidateSet("discovery-server", "auth-service", "client-service", "event-service", "reservation-service", "api-gateway", "frontend")]
    [string]$ServiceName
)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting $ServiceName" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Get the root directory
# Use the script's directory as the workspace root so services under the current workspace are found
$rootDir = $PSScriptRoot
$servicePath = Join-Path $rootDir $ServiceName

# Check if service directory exists
if (-not (Test-Path $servicePath)) {
    Write-Host "❌ Service directory not found: $servicePath" -ForegroundColor Red
    exit 1
}

Write-Host "Starting $ServiceName..." -ForegroundColor Green
Write-Host "Service path: $servicePath" -ForegroundColor Gray
Write-Host ""

# Check service type and start accordingly
if ($ServiceName -eq "frontend") {
    # Frontend is npm-based
    $packageJson = Join-Path $servicePath "package.json"
    if (-not (Test-Path $packageJson)) {
        Write-Host "❌ package.json not found in: $servicePath" -ForegroundColor Red
        exit 1
    }
    
    Set-Location $servicePath
    npm run dev
}
else {
    # Backend services are Maven-based
    $mvnwCmd = Join-Path $servicePath "mvnw.cmd"
    if (-not (Test-Path $mvnwCmd)) {
        Write-Host "❌ Maven wrapper not found in: $servicePath" -ForegroundColor Red
        exit 1
    }
    
    Set-Location $servicePath
    & .\mvnw.cmd spring-boot:run
}
