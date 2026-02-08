# Flyway Repair Script for client-service
# This script repairs the Flyway schema history to fix checksum mismatches

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Flyway Repair for client-service" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Set PostgreSQL connection details
$env:PGPASSWORD = "postgres"
$DB_HOST = "localhost"
$DB_PORT = "5433"
$DB_NAME = "clients_db"
$DB_USER = "postgres"

Write-Host "Connecting to database: $DB_NAME on $DB_HOST:$DB_PORT" -ForegroundColor Yellow
Write-Host ""

# Option 1: Clear Flyway schema history (nuclear option - use with caution)
Write-Host "WARNING: This will clear the Flyway schema history!" -ForegroundColor Red
Write-Host "The database schema will remain intact, but Flyway will re-baseline." -ForegroundColor Yellow
Write-Host ""
$confirmation = Read-Host "Do you want to proceed? (yes/no)"

if ($confirmation -eq "yes") {
    Write-Host ""
    Write-Host "Clearing Flyway schema history..." -ForegroundColor Yellow
    
    $query = "DELETE FROM flyway_schema_history WHERE version IN ('2', '3');"
    
    & psql -h $DB_HOST -p $DB_PORT -U $DB_USER -d $DB_NAME -c $query
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Flyway schema history cleared successfully!" -ForegroundColor Green
        Write-Host ""
        Write-Host "You can now restart the client-service." -ForegroundColor Green
    }
    else {
        Write-Host "❌ Failed to clear Flyway schema history" -ForegroundColor Red
    }
}
else {
    Write-Host "Operation cancelled." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Press any key to exit..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
