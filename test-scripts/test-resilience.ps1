# test-resilience.ps1 - Script PowerShell pour tester les patterns de résilience Resilience4j

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "Test de Résilience - Resilience4j" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

# Configuration
$EVENT_SERVICE = "http://localhost:8082"
$RESERVATION_SERVICE = "http://localhost:8083"
$GATEWAY = "http://localhost:8080"
$AUTH_SERVICE = "http://localhost:8085"

# Variables globales
$global:TOKEN = $null

# Fonction pour obtenir un token
function Get-AuthToken {
    Write-Host "🔐 Récupération du token d'authentification..." -ForegroundColor Yellow
    
    $body = @{
        username = "admin"
        password = "admin123"
    } | ConvertTo-Json

    try {
        $response = Invoke-RestMethod -Uri "$AUTH_SERVICE/api/auth/login" `
            -Method Post `
            -ContentType "application/json" `
            -Body $body
        
        $global:TOKEN = $response.accessToken
        
        if ($global:TOKEN) {
            Write-Host "✅ Token obtenu avec succès" -ForegroundColor Green
            return $true
        } else {
            Write-Host "❌ Échec de l'authentification" -ForegroundColor Red
            return $false
        }
    } catch {
        Write-Host "❌ Erreur lors de l'authentification: $_" -ForegroundColor Red
        return $false
    }
}

# Fonction utilitaire pour faire des requêtes avec token
function Invoke-ApiRequest {
    param(
        [string]$Url,
        [string]$Method = "GET"
    )
    
    $headers = @{
        "Authorization" = "Bearer $global:TOKEN"
    }
    
    try {
        $response = Invoke-WebRequest -Uri $Url -Method $Method -Headers $headers -UseBasicParsing
        return @{
            StatusCode = $response.StatusCode
            Content = $response.Content | ConvertFrom-Json
            Success = $true
        }
    } catch {
        return @{
            StatusCode = $_.Exception.Response.StatusCode.value__
            Content = $null
            Success = $false
            Error = $_.Exception.Message
        }
    }
}

# Test 1: Circuit Breaker en état CLOSED (normal)
function Test-CircuitBreakerClosed {
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "TEST 1: Circuit Breaker CLOSED (Normal)" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    
    Write-Host "Appel à /api/events/1/statistics..." -ForegroundColor Yellow
    
    $result = Invoke-ApiRequest -Url "$EVENT_SERVICE/api/events/1/statistics"
    
    if ($result.Success -and $result.StatusCode -eq 200) {
        Write-Host "✅ Test réussi - Circuit CLOSED fonctionnel" -ForegroundColor Green
        Write-Host "Réponse:" -ForegroundColor Cyan
        $result.Content | ConvertTo-Json -Depth 3 | Write-Host
    } else {
        Write-Host "⚠️  Code HTTP: $($result.StatusCode)" -ForegroundColor Yellow
        if ($result.Error) {
            Write-Host "Erreur: $($result.Error)" -ForegroundColor Red
        }
    }
    
    # Vérifier l'état du circuit breaker
    Write-Host ""
    Write-Host "État du circuit breaker:" -ForegroundColor Cyan
    $cbResult = Invoke-ApiRequest -Url "$EVENT_SERVICE/actuator/circuitbreakers"
    
    if ($cbResult.Success) {
        $state = $cbResult.Content.circuitBreakers.reservationService.state
        Write-Host "État: $state" -ForegroundColor $(if ($state -eq "CLOSED") { "Green" } else { "Yellow" })
    }
}

# Test 2: Fallback (Service down)
function Test-Fallback {
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "TEST 2: Fallback (Simuler service down)" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "⚠️  ATTENTION: Ce test nécessite que reservation-service soit arrêté" -ForegroundColor Yellow
    Write-Host "Arrêter reservation-service et appuyer sur Entrée..." -ForegroundColor Yellow
    Read-Host
    
    Write-Host "Appel avec service down..." -ForegroundColor Yellow
    $result = Invoke-ApiRequest -Url "$EVENT_SERVICE/api/events/1/statistics"
    
    Write-Host "Réponse:" -ForegroundColor Cyan
    if ($result.Content) {
        $result.Content | ConvertTo-Json -Depth 3 | Write-Host
        
        $reservationCount = $result.Content.reservationCount
        
        if ($reservationCount -eq 0 -and $result.StatusCode -eq 200) {
            Write-Host "✅ Fallback fonctionnel (reservationCount = 0)" -ForegroundColor Green
        } else {
            Write-Host "❌ Fallback non déclenché (reservationCount = $reservationCount)" -ForegroundColor Red
        }
    } else {
        Write-Host "❌ Pas de réponse reçue" -ForegroundColor Red
    }
}

# Test 3: Circuit Breaker OPEN (défaillances répétées)
function Test-CircuitBreakerOpen {
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "TEST 3: Circuit Breaker OPEN" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "Envoi de 10 requêtes pour ouvrir le circuit..." -ForegroundColor Yellow
    
    for ($i = 1; $i -le 10; $i++) {
        Invoke-ApiRequest -Url "$EVENT_SERVICE/api/events/1/statistics" | Out-Null
        Write-Host "." -NoNewline
    }
    
    Write-Host ""
    Write-Host "État du circuit breaker après 10 échecs:" -ForegroundColor Cyan
    $result = Invoke-ApiRequest -Url "$EVENT_SERVICE/actuator/circuitbreakers"
    
    if ($result.Success) {
        $state = $result.Content.circuitBreakers.reservationService.state
        Write-Host "État: $state" -ForegroundColor Cyan
        
        if ($state -eq "OPEN" -or $state -eq "HALF_OPEN") {
            Write-Host "✅ Circuit breaker $state comme attendu" -ForegroundColor Green
        } else {
            Write-Host "⚠️  État: $state (peut nécessiter plus d'appels)" -ForegroundColor Yellow
        }
        
        Write-Host ""
        Write-Host "Détails:" -ForegroundColor Cyan
        $result.Content.circuitBreakers.reservationService | ConvertTo-Json -Depth 3 | Write-Host
    }
}

# Test 4: Rate Limiter
function Test-RateLimiter {
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "TEST 4: Rate Limiter (10 requêtes/sec)" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "⚠️  Redémarrer reservation-service avant ce test" -ForegroundColor Yellow
    Read-Host "Appuyer sur Entrée pour continuer..."
    
    Write-Host "Envoi de 15 requêtes simultanées (limite: 10/sec)..." -ForegroundColor Yellow
    
    $success = 0
    $failed = 0
    
    for ($i = 1; $i -le 15; $i++) {
        $result = Invoke-ApiRequest -Url "$EVENT_SERVICE/api/events/1/statistics"
        
        if ($result.Success -and $result.StatusCode -eq 200) {
            $success++
        } else {
            $failed++
        }
    }
    
    Write-Host ""
    Write-Host "Résultats:" -ForegroundColor Cyan
    Write-Host "  - Succès: $success" -ForegroundColor Green
    Write-Host "  - Échecs: $failed" -ForegroundColor Red
    
    if ($failed -gt 0) {
        Write-Host "✅ Rate Limiter actif (certaines requêtes rejetées)" -ForegroundColor Green
    } else {
        Write-Host "⚠️  Toutes les requêtes ont réussi (Rate Limiter peut nécessiter ajustement)" -ForegroundColor Yellow
    }
}

# Test 5: Gateway Circuit Breaker
function Test-GatewayCircuitBreaker {
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "TEST 5: Gateway Circuit Breaker" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "⚠️  Arrêter event-service pour ce test" -ForegroundColor Yellow
    Read-Host "Appuyer sur Entrée pour continuer..."
    
    Write-Host "Appel via le gateway avec service down..." -ForegroundColor Yellow
    $result = Invoke-ApiRequest -Url "$GATEWAY/api/events/1"
    
    Write-Host "Réponse fallback du gateway:" -ForegroundColor Cyan
    if ($result.Content) {
        $result.Content | ConvertTo-Json -Depth 3 | Write-Host
    }
    
    if ($result.StatusCode -eq 503) {
        Write-Host "✅ Gateway fallback fonctionnel (503 Service Unavailable)" -ForegroundColor Green
    } else {
        Write-Host "⚠️  Code HTTP: $($result.StatusCode)" -ForegroundColor Yellow
    }
}

# Test 6: Métriques Actuator
function Test-ActuatorMetrics {
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "TEST 6: Métriques Actuator Resilience4j" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    
    Write-Host "Métriques disponibles:" -ForegroundColor Cyan
    $metricsResult = Invoke-ApiRequest -Url "$EVENT_SERVICE/actuator/metrics"
    
    if ($metricsResult.Success) {
        $resilience4jMetrics = $metricsResult.Content.names | Where-Object { $_ -like "resilience4j*" }
        $resilience4jMetrics | ForEach-Object { Write-Host "  - $_" -ForegroundColor Gray }
    }
    
    Write-Host ""
    Write-Host "État détaillé circuit breaker:" -ForegroundColor Cyan
    $cbResult = Invoke-ApiRequest -Url "$EVENT_SERVICE/actuator/circuitbreakers"
    
    if ($cbResult.Success) {
        $cbResult.Content.circuitBreakers.reservationService | ConvertTo-Json -Depth 3 | Write-Host
    }
    
    Write-Host ""
    Write-Host "État rate limiters:" -ForegroundColor Cyan
    $rlResult = Invoke-ApiRequest -Url "$EVENT_SERVICE/actuator/ratelimiters"
    
    if ($rlResult.Success) {
        $rlResult.Content | ConvertTo-Json -Depth 3 | Write-Host
    }
}

# Menu principal
function Show-Menu {
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "Menu de Test" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "1. Test 1: Circuit Breaker CLOSED" -ForegroundColor White
    Write-Host "2. Test 2: Fallback (service down)" -ForegroundColor White
    Write-Host "3. Test 3: Circuit Breaker OPEN" -ForegroundColor White
    Write-Host "4. Test 4: Rate Limiter" -ForegroundColor White
    Write-Host "5. Test 5: Gateway Circuit Breaker" -ForegroundColor White
    Write-Host "6. Test 6: Métriques Actuator" -ForegroundColor White
    Write-Host "7. Exécuter tous les tests" -ForegroundColor Yellow
    Write-Host "0. Quitter" -ForegroundColor Red
    Write-Host ""
    
    $choice = Read-Host "Choisir un test (0-7)"
    
    switch ($choice) {
        "1" { Test-CircuitBreakerClosed }
        "2" { Test-Fallback }
        "3" { Test-CircuitBreakerOpen }
        "4" { Test-RateLimiter }
        "5" { Test-GatewayCircuitBreaker }
        "6" { Test-ActuatorMetrics }
        "7" {
            Test-CircuitBreakerClosed
            Test-Fallback
            Test-CircuitBreakerOpen
            Test-RateLimiter
            Test-GatewayCircuitBreaker
            Test-ActuatorMetrics
        }
        "0" { 
            Write-Host "Au revoir!" -ForegroundColor Green
            exit 
        }
        default { 
            Write-Host "Choix invalide" -ForegroundColor Red 
        }
    }
    
    Show-Menu
}

# Point d'entrée principal
function Main {
    if (Get-AuthToken) {
        Show-Menu
    } else {
        Write-Host "Impossible de continuer sans authentification" -ForegroundColor Red
        exit 1
    }
}

# Exécuter le script
Main
