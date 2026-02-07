# ============================================================================
# Compile All Services Script
# ============================================================================
# Compiles all microservices and reports results

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Compiling All Services" -ForegroundColor Cyan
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

# Define all services
$services = @(
    "discovery-server",
    "auth-service",
    "client-service",
    "event-service",
    "reservation-service",
    "api-gateway"
)

$successCount = 0
$failedCount = 0
$results = @()

foreach ($service in $services) {
    $servicePath = Join-Path $rootDir $service
    
    Write-Host "Compiling $service..." -ForegroundColor Yellow
    
    if (-not (Test-Path $servicePath)) {
        Write-Host "  Service directory not found: $service" -ForegroundColor Red
        $failedCount++
        $results += [PSCustomObject]@{
            Service = $service
            Status  = "NOT FOUND"
        }
        continue
    }
    
    Push-Location $servicePath
    
    try {
        $output = & .\mvnw.cmd clean compile -DskipTests 2>&1 | Out-String
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "  $service - SUCCESS" -ForegroundColor Green
            $successCount++
            $results += [PSCustomObject]@{
                Service = $service
                Status  = "SUCCESS"
            }
        }
        else {
            Write-Host "  $service - FAILED" -ForegroundColor Red
            $failedCount++
            $results += [PSCustomObject]@{
                Service = $service
                Status  = "FAILED"
            }
        }
    }
    catch {
        Write-Host "  $service - ERROR: $_" -ForegroundColor Red
        $failedCount++
        $results += [PSCustomObject]@{
            Service = $service
            Status  = "ERROR"
        }
    }
    finally {
        Pop-Location
    }
    
    Write-Host ""
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Compilation Summary" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Success: $successCount" -ForegroundColor Green
Write-Host "  Failed:  $failedCount" -ForegroundColor Red
Write-Host ""

Write-Host "Detailed Results:" -ForegroundColor Cyan
$results | Format-Table -AutoSize

if ($failedCount -eq 0) {
    Write-Host "All services compiled successfully!" -ForegroundColor Green
}
else {
    Write-Host "Some services failed to compile." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Press any key to exit..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
