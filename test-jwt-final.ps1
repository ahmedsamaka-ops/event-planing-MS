# Test Final - Système JWT
Write-Host "======================================"
Write-Host "  TEST FINAL - SYSTEME JWT"
Write-Host "======================================"
Write-Host ""

$allPassed = $true

# TEST 1: Login
Write-Host "[1/5] Login et génération de token..." -ForegroundColor Yellow
try {
    $loginPayload = @{
        username = "eventmanager"
        password = "manager123"
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "http://localhost:8085/api/auth/login" -Method Post -Body $loginPayload -ContentType "application/json"
    
    $token = $response.accessToken
    $refreshToken = $response.refreshToken
    Write-Host "      OK - Login réussi" -ForegroundColor Green
    Write-Host "      OK - Token JWT généré" -ForegroundColor Green
    Write-Host "      OK - Refresh token généré" -ForegroundColor Green
} catch {
    Write-Host "      ERREUR" -ForegroundColor Red
    $allPassed = $false
}
Write-Host ""

# TEST 2: Structure du token
Write-Host "[2/5] Validation structure token..." -ForegroundColor Yellow
try {
    $payload = $token.Split('.')[1]
    $padding = 4 - ($payload.Length % 4)
    if ($padding -ne 4) { $payload += "=" * $padding }
    $decoded = [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String($payload))
    $tokenData = $decoded | ConvertFrom-Json
    
    Write-Host "      OK - Username: $($tokenData.sub)" -ForegroundColor Green
    Write-Host "      OK - Roles: $($tokenData.roles)" -ForegroundColor Green
} catch {
    Write-Host "      ERREUR" -ForegroundColor Red
    $allPassed = $false
}
Write-Host ""

# TEST 3: Refresh token
Write-Host "[3/5] Test refresh token..." -ForegroundColor Yellow
try {
    $refreshPayload = @{ refreshToken = $refreshToken } | ConvertTo-Json
    $refreshResponse = Invoke-RestMethod -Uri "http://localhost:8085/api/auth/refresh" -Method Post -Body $refreshPayload -ContentType "application/json"
    
    Write-Host "      OK - Nouveau token généré" -ForegroundColor Green
} catch {
    Write-Host "      ERREUR" -ForegroundColor Red
    $allPassed = $false
}
Write-Host ""

# TEST 4: Accès avec JWT valide
Write-Host "[4/5] Accès endpoint protégé avec JWT..." -ForegroundColor Yellow
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

try {
    $result = Invoke-RestMethod -Uri "http://localhost:8082/api/test/events/publish" -Method Post -Headers $headers -Body '{}'
    Write-Host "      OK - Accès autorisé avec JWT" -ForegroundColor Green
} catch {
    Write-Host "      ERREUR - JWT valide refusé" -ForegroundColor Red
    $allPassed = $false
}
Write-Host ""

# TEST 5: Rejet token invalide
Write-Host "[5/5] Rejet des tokens invalides..." -ForegroundColor Yellow
$badHeaders = @{
    "Authorization" = "Bearer eyJhbGciOiJIUzI1NiJ9.INVALID.TOKEN"
    "Content-Type" = "application/json"
}

try {
    Invoke-RestMethod -Uri "http://localhost:8082/api/events" -Method Get -Headers $badHeaders | Out-Null
    Write-Host "      ERREUR - Token invalide accepté!" -ForegroundColor Red
    $allPassed = $false
} catch {
    Write-Host "      OK - Token invalide rejeté" -ForegroundColor Green
}
Write-Host ""

# RESULTAT
Write-Host "======================================"
if ($allPassed) {
    Write-Host "  TOUS LES TESTS REUSSIS"  -ForegroundColor Green
} else {
    Write-Host "  CERTAINS TESTS ONT ECHOUE" -ForegroundColor Red
}
Write-Host "======================================"
Write-Host ""

Write-Host "FONCTIONNALITES IMPLEMENTEES:"
Write-Host "  - Service d'authentification centralisé"
Write-Host "  - Génération de tokens JWT"
Write-Host "  - Validation de tokens dans microservices"
Write-Host "  - Contrôle d'accès par rôles (RBAC)"
Write-Host "  - Endpoints login/register/refresh"
Write-Host "  - Refresh tokens persistants"
Write-Host "  - CORS activé, CSRF désactivé"
Write-Host ""
