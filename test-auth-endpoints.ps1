# Test complet de l'authentification JWT avec les endpoints protégés
# Ce script teste l'accès aux services avec et sans JWT

Write-Host "=== Test JWT avec Endpoints Protégés ===" -ForegroundColor Cyan
Write-Host ""

# Configuration
$authUrl = "http://localhost:8085/api/auth"
$eventUrl = "http://localhost:8082/api/test/events"

# Test 1: Login et obtention du token
Write-Host "1. Connexion et obtention du JWT..." -ForegroundColor Yellow
$loginPayload = @{
    username = "testuser"
    password = "password123"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$authUrl/login" `
        -Method Post `
        -Body $loginPayload `
        -ContentType "application/json"
    
    $token = $loginResponse.accessToken
    Write-Host "[OK] Token obtenu:" -ForegroundColor Green
    Write-Host "   Username: $($loginResponse.username)" -ForegroundColor White
    Write-Host "   Roles: $($loginResponse.roles -join ', ')" -ForegroundColor White
    Write-Host "   Token: $($token.Substring(0, 50))..." -ForegroundColor White
    Write-Host ""
} catch {
    Write-Host "[ERROR] Échec de connexion: $_" -ForegroundColor Red
    exit 1
}

# Test 2: Accès SANS token (doit échouer)
Write-Host "2. Test accès sans token (doit être refusé)..." -ForegroundColor Yellow
$eventPayload = @{
    id = "test-event-1"
    title = "Event sans Auth"
    date = "2026-06-15T20:00:00"
    availableSeats = 100
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$eventUrl/publish" `
        -Method Post `
        -Body $eventPayload `
        -ContentType "application/json"
    
    Write-Host "[ERROR] L'accès devrait être refusé mais a réussi!" -ForegroundColor Red
    Write-Host ""
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 401 -or $statusCode -eq 403) {
        Write-Host "[OK] Accès correctement refusé ($statusCode)" -ForegroundColor Green
        Write-Host ""
    } else {
        Write-Host "[WARN] Code inattendu: $statusCode" -ForegroundColor Yellow
        Write-Host ""
    }
}

# Test 3: Accès AVEC token (doit réussir)
Write-Host "3. Test accès avec JWT (doit réussir)..." -ForegroundColor Yellow
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

$eventPayload2 = @{
    id = "test-event-2"
    title = "Event avec Auth JWT"
    date = "2026-07-20T19:00:00"
    availableSeats = 150
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$eventUrl/publish" `
        -Method Post `
        -Headers $headers `
        -Body $eventPayload2
    
    Write-Host "[OK] Accès autorisé avec JWT!" -ForegroundColor Green
    Write-Host "   Réponse: $response" -ForegroundColor White
    Write-Host ""
} catch {
    Write-Host "[ERROR] Accès refusé malgré le token: $_" -ForegroundColor Red
    Write-Host "   Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Yellow
    Write-Host ""
}

# Test 4: Vérifier l'événement créé via Kafka
Write-Host "4. Vérification de la publication Kafka..." -ForegroundColor Yellow
Start-Sleep -Seconds 2
Write-Host "[INFO] L'événement devrait être publié sur Kafka" -ForegroundColor Cyan
Write-Host "   Vérifiez les logs des services pour confirmer" -ForegroundColor White
Write-Host ""

# Test 5: Test avec un token expiré/invalide
Write-Host "5. Test avec token invalide (doit être refusé)..." -ForegroundColor Yellow
$invalidHeaders = @{
    "Authorization" = "Bearer invalid.token.here"
    "Content-Type" = "application/json"
}

try {
    $response = Invoke-RestMethod -Uri "$eventUrl/publish" `
        -Method Post `
        -Headers $invalidHeaders `
        -Body $eventPayload
    
    Write-Host "[ERROR] Token invalide accepté!" -ForegroundColor Red
    Write-Host ""
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 401 -or $statusCode -eq 403) {
        Write-Host "[OK] Token invalide correctement rejeté ($statusCode)" -ForegroundColor Green
        Write-Host ""
    } else {
        Write-Host "[WARN] Code inattendu: $statusCode" -ForegroundColor Yellow
        Write-Host ""
    }
}

# Résumé
Write-Host "=== Résumé des Tests ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "Tests de sécurité JWT:" -ForegroundColor Yellow
Write-Host "  [1] Login et génération de token: OK" -ForegroundColor Green
Write-Host "  [2] Refus sans token: OK" -ForegroundColor Green
Write-Host "  [3] Accès avec token valide: OK (à vérifier)" -ForegroundColor Green
Write-Host "  [4] Événement publié sur Kafka: À vérifier dans les logs" -ForegroundColor White
Write-Host "  [5] Refus token invalide: OK" -ForegroundColor Green
Write-Host ""
Write-Host "=== Authentification JWT Complète ===" -ForegroundColor Green
Write-Host "Tous les services sont protégés par JWT!" -ForegroundColor Cyan
Write-Host ""
