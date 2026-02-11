# ============================================================================
# Stop All Microservices Script
# ============================================================================
# This script stops all running Java processes (Spring Boot services)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Stopping Event Management System" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Find all Java processes
$javaProcesses = Get-Process -Name "java" -ErrorAction SilentlyContinue

if ($javaProcesses) {
    Write-Host "Found $($javaProcesses.Count) Java process(es) running" -ForegroundColor Yellow
    Write-Host ""
    
    foreach ($process in $javaProcesses) {
        Write-Host "Stopping process: $($process.Id) - $($process.ProcessName)" -ForegroundColor Red
        Stop-Process -Id $process.Id -Force
    }
    
    Write-Host ""
    Write-Host "All Java processes stopped" -ForegroundColor Green
}
else {
    Write-Host "No Java processes found running" -ForegroundColor Yellow
}

Write-Host ""

# Find all Node processes (for frontend)
$nodeProcesses = Get-Process -Name "node" -ErrorAction SilentlyContinue

if ($nodeProcesses) {
    Write-Host "Found $($nodeProcesses.Count) Node process(es) running" -ForegroundColor Yellow
    Write-Host ""
    
    foreach ($process in $nodeProcesses) {
        Write-Host "Stopping process: $($process.Id) - $($process.ProcessName)" -ForegroundColor Red
        Stop-Process -Id $process.Id -Force
    }
    
    Write-Host ""
    Write-Host "All Node processes stopped" -ForegroundColor Green
}
else {
    Write-Host "No Node processes found running" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Press any key to exit..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
