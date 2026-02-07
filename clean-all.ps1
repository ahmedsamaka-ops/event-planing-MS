$projects = @("discovery-server", "auth-service", "client-service", "event-service", "reservation-service", "api-gateway")

$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"

Write-Host "========================================"
Write-Host "Cleaning All Services"
Write-Host "========================================"

foreach ($project in $projects) {
    Write-Host "Cleaning $project..."
    Set-Location $project
    # Use call to avoid batch job termination prompt issues if running from another batch context, 
    # though here we are in PS. We use cmd /c but prevent interaction.
    $process = Start-Process -FilePath "..\mvnw.cmd" -ArgumentList "clean" -NoNewWindow -PassThru -Wait
    
    if ($process.ExitCode -ne 0) {
        Write-Host "  $project - FAILED to clean" -ForegroundColor Red
    }
    else {
        Write-Host "  $project - CLEANED" -ForegroundColor Green
    }
    Set-Location ..
}

Write-Host "========================================"
Write-Host "Clean Complete"
Write-Host "========================================"
