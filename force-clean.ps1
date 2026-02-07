$projects = @("discovery-server", "auth-service", "client-service", "event-service", "reservation-service", "api-gateway")

Write-Host "========================================"
Write-Host "Force Cleaning Target Directories"
Write-Host "========================================"

foreach ($project in $projects) {
    # Fix: Join-Path only takes 2 args
    $projectPath = Join-Path $PSScriptRoot $project
    $targetPath = Join-Path $projectPath "target"
    
    if (Test-Path $targetPath) {
        Write-Host "Removing $targetPath..."
        try {
            Remove-Item -Path $targetPath -Recurse -Force -ErrorAction Stop
            Write-Host "  CLEANED" -ForegroundColor Green
        }
        catch {
            Write-Host "  FAILED to remove: $_" -ForegroundColor Red
        }
    }
    else {
        Write-Host "  $project target not found (already clean)" -ForegroundColor Gray
    }
}

Write-Host "========================================"
Write-Host "Force Clean Complete"
Write-Host "========================================"
