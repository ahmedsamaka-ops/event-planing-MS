# Script to stop all running microservices
# Finds and kills all Java processes running the microservices

Write-Host "=== Stopping All Microservices ===" -ForegroundColor Red

$services = @(
    "DiscoveryServerApplication",
    "ApiGatewayApplication",
    "EventServiceApplication",
    "ReservationServiceApplication",
    "ClientServiceApplication"
)

foreach ($service in $services) {
    Write-Host "Stopping $service..." -ForegroundColor Yellow
    Get-Process java -ErrorAction SilentlyContinue | Where-Object {
        $_.CommandLine -like "*$service*"
    } | ForEach-Object {
        Write-Host "  Killing process $($_.Id)..." -ForegroundColor Gray
        Stop-Process -Id $_.Id -Force
    }
}

Write-Host "`n=== All services stopped ===" -ForegroundColor Green
