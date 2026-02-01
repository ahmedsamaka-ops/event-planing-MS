Write-Host "=== Test JWT Authentication E2E ===" -ForegroundColor Cyan
Write-Host ""

# 1. Login et obtenir le token
Write-Host "1. Login..." -ForegroundColor Yellow
$loginPayload = @{
    username = "eventmanager"
    password = "manager123"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8085/api/auth/login" `
    -Method Post `
    -Body $loginPayload `
    -ContentType "application/json"

$token = $response.accessToken
Write-Host "   Token: $($token.Substring(0,50))..." -ForegroundColor Green
Write-Host ""

# 2. Accès SANS token (devrait être bloqué)
Write-Host "2. Accès SANS token..." -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "http://localhost:8082/api/test/events/publish" `
        -Method Post `
        -Body '{}' `
        -ContentType "application/json" | Out-Null
    Write-Host "   [ERROR] Should be blocked!" -ForegroundColor Red
} catch {
    Write-Host "   [OK] Correctly blocked (403)" -ForegroundColor Green
}
Write-Host ""

# 3. Accès AVEC token JWT (devrait fonctionner)
Write-Host "3. Accès AVEC token JWT..." -ForegroundColor Yellow
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

try {
    $result = Invoke-RestMethod -Uri "http://localhost:8082/api/test/events/publish" `
        -Method Post `
        -Headers $headers `
        -Body '{}'
    
    Write-Host "   [OK] Access granted!" -ForegroundColor Green
    Write-Host "   Response: $result" -ForegroundColor White
} catch {
    Write-Host "   [ERROR] Access denied: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "   Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
}

Write-Host ""
Write-Host "=== DONE ===" -ForegroundColor Cyan
