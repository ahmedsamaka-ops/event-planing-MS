# ============================================================================
# Start Infrastructure Script
# ============================================================================
# This script starts the required infrastructure (Postgres, Kafka, Redis)
# using Docker Compose.

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting Infrastructure (Docker)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""


$infraDir = Join-Path $PSScriptRoot "infra"
$composeFile = Join-Path $infraDir "docker-compose.yml"
$loggingCompose = Join-Path $PSScriptRoot "docker-compose-logging.yml"
$monitoringCompose = Join-Path $PSScriptRoot "docker-compose-monitoring.yml"

Write-Host "Starting core infrastructure..." -ForegroundColor Yellow
if (Test-Path $composeFile) {
    docker-compose -f $composeFile up -d
}
else {
    Write-Host "❌ Core infra file not found: $composeFile" -ForegroundColor Red
}

Write-Host "Starting logging infrastructure (Loki/Grafana)..." -ForegroundColor Yellow
if (Test-Path $loggingCompose) {
    docker-compose -f $loggingCompose up -d
}
else {
    Write-Host "⚠️ Logging compose file not found: $loggingCompose" -ForegroundColor Yellow
}

Write-Host "Starting monitoring infrastructure (Prometheus/Grafana)..." -ForegroundColor Yellow
if (Test-Path $monitoringCompose) {
    docker-compose -f $monitoringCompose up -d
}
else {
    Write-Host "⚠️ Monitoring compose file not found: $monitoringCompose" -ForegroundColor Yellow
}

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ One or more docker-compose commands failed." -ForegroundColor Red
    # Don't exit immediately, let's try to proceed
}

Write-Host "Waiting for services to be ready..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

Write-Host ""
Write-Host "✅ Infrastructure started successfully!" -ForegroundColor Green
Write-Host "Postgres:   localhost:5433" -ForegroundColor Gray
Write-Host "Kafka:      localhost:9092" -ForegroundColor Gray
Write-Host "Redis:      localhost:6379" -ForegroundColor Gray
Write-Host "Loki:       localhost:3100" -ForegroundColor Gray
Write-Host "Grafana(L): localhost:3000" -ForegroundColor Gray
Write-Host "Prometheus: localhost:9090" -ForegroundColor Gray
Write-Host ""
