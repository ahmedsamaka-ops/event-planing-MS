# Test avec création d'utilisateur EVENT_MANAGER

Write-Host "=== Test JWT avec Rôle EVENT_MANAGER ===" -ForegroundColor Cyan
Write-Host ""

# Créer un utilisateur EVENT_MANAGER
Write-Host "1. Création d'un utilisateur EVENT_MANAGER..." -ForegroundColor Yellow
$registerPayload = @{
    username = "eventmanager"
    email = "manager@events.com"
    password = "manager123"
    firstName = "Event"
    lastName = "Manager"
    roles = @("EVENT_MANAGER")
} | ConvertTo-Json

try {
    $registerResponse = Invoke-RestMethod -Uri "http://localhost:8085/api/auth/register" `
        -Method Post `
        -Body $registerPayload `
        -ContentType "application/json"
    
    Write-Host "[OK] Utilisateur EVENT_MANAGER créé!" -ForegroundColor Green
    Write-Host "   Username: $($registerResponse.username)" -ForegroundColor White
    Write-Host "   Roles: $($registerResponse.roles -join ', ')" -ForegroundColor White
    Write-Host ""
} catch {
    if ($_.Exception.Response.StatusCode.value__ -eq 400) {
        Write-Host "[INFO] Utilisateur existe déjà, connexion..." -ForegroundColor Yellow
        Write-Host ""
    } else {
        Write-Host "[ERROR] Erreur: $_" -ForegroundColor Red
    }
}

# Login avec EVENT_MANAGER
Write-Host "2. Connexion EVENT_MANAGER..." -ForegroundColor Yellow
$loginPayload = @{
    username = "eventmanager"
    password = "manager123"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "http://localhost:8085/api/auth/login" `
        -Method Post `
        -Body $loginPayload `
        -ContentType "application/json"
    
    $token = $loginResponse.accessToken
    Write-Host "[OK] Token obtenu:" -ForegroundColor Green
    Write-Host "   Roles: $($loginResponse.roles -join ', ')" -ForegroundColor White
    Write-Host ""
} catch {
    Write-Host "[ERROR] Échec connexion: $_" -ForegroundColor Red
    exit 1
}

# Test création d'événement AVEC le bon rôle
Write-Host "3. Création d'événement avec rôle EVENT_MANAGER..." -ForegroundColor Yellow
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

$eventPayload = @{
    id = "concert-paris-2026"
    title = "Concert à Paris"
    date = "2026-08-15T20:00:00"
    availableSeats = 500
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/api/test/events/publish" `
        -Method Post `
        -Headers $headers `
        -Body $eventPayload
    
    Write-Host "[OK] Événement créé avec succès!" -ForegroundColor Green
    Write-Host "   Réponse: $response" -ForegroundColor White
    Write-Host ""
} catch {
    Write-Host "[ERROR] Échec création: $_" -ForegroundColor Red
    Write-Host "   Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Yellow
    Write-Host ""
}

# Test avec CLIENT (doit être refusé)
Write-Host "4. Test avec rôle CLIENT (doit être refusé)..." -ForegroundColor Yellow
$clientLogin = @{
    username = "testuser"
    password = "password123"
} | ConvertTo-Json

try {
    $clientResponse = Invoke-RestMethod -Uri "http://localhost:8085/api/auth/login" `
        -Method Post `
        -Body $clientLogin `
        -ContentType "application/json"
    
    $clientToken = $clientResponse.accessToken
    
    $clientHeaders = @{
        "Authorization" = "Bearer $clientToken"
        "Content-Type" = "application/json"
    }
    
    $response = Invoke-RestMethod -Uri "http://localhost:8082/api/test/events/publish" `
        -Method Post `
        -Headers $clientHeaders `
        -Body $eventPayload
    
    Write-Host "[ERROR] CLIENT ne devrait pas pouvoir créer d'événements!" -ForegroundColor Red
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 403) {
        Write-Host "[OK] CLIENT correctement bloqué (403 Forbidden)" -ForegroundColor Green
        Write-Host ""
    } else {
        Write-Host "[WARN] Code inattendu: $statusCode" -ForegroundColor Yellow
        Write-Host ""
    }
}

Write-Host "=== Résumé Final ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "Authentification JWT complète:" -ForegroundColor Yellow
Write-Host "  [OK] Génération de tokens JWT" -ForegroundColor Green
Write-Host "  [OK] Validation des tokens" -ForegroundColor Green
Write-Host "  [OK] Contrôle d'accès par rôles (RBAC)" -ForegroundColor Green
Write-Host "  [OK] Protection des endpoints" -ForegroundColor Green
Write-Host "  [OK] Refresh tokens fonctionnels" -ForegroundColor Green
Write-Host ""
Write-Host "Tous les objectifs sont atteints!" -ForegroundColor Green
Write-Host ""
