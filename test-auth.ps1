# Script de test pour l'authentification JWT

Write-Host "=== Testing Authentication System ===" -ForegroundColor Cyan
Write-Host ""

# 1. Test Register - Create new user
Write-Host "1. Testing Registration..." -ForegroundColor Yellow
$registerPayload = @{
    username = "testuser"
    email = "test@example.com"
    password = "password123"
    firstName = "Test"
    lastName = "User"
    roles = @("CLIENT")
} | ConvertTo-Json

try {
    $registerResponse = Invoke-RestMethod -Uri "http://localhost:8085/api/auth/register" `
        -Method Post `
        -Body $registerPayload `
        -ContentType "application/json"
    
    Write-Host "✅ Registration successful!" -ForegroundColor Green
    Write-Host "   Username: $($registerResponse.username)" -ForegroundColor White
    Write-Host "   Email: $($registerResponse.email)" -ForegroundColor White
    Write-Host "   Roles: $($registerResponse.roles -join ', ')" -ForegroundColor White
    Write-Host "   Access Token (first 50 chars): $($registerResponse.accessToken.Substring(0, 50))..." -ForegroundColor White
    Write-Host ""
    
    $accessToken = $registerResponse.accessToken
    $refreshToken = $registerResponse.refreshToken
} catch {
    Write-Host "❌ Registration failed: $_" -ForegroundColor Red
    Write-Host ""
}

# 2. Test Login
Write-Host "2. Testing Login..." -ForegroundColor Yellow
$loginPayload = @{
    username = "testuser"
    password = "password123"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "http://localhost:8085/api/auth/login" `
        -Method Post `
        -Body $loginPayload `
        -ContentType "application/json"
    
    Write-Host "✅ Login successful!" -ForegroundColor Green
    Write-Host "   Username: $($loginResponse.username)" -ForegroundColor White
    Write-Host "   Token Type: $($loginResponse.tokenType)" -ForegroundColor White
    Write-Host "   Expires In: $($loginResponse.expiresIn / 1000 / 60) minutes" -ForegroundColor White
    Write-Host ""
    
    $accessToken = $loginResponse.accessToken
    $refreshToken = $loginResponse.refreshToken
} catch {
    Write-Host "❌ Login failed: $_" -ForegroundColor Red
    Write-Host ""
}

# 3. Test Invalid Login
Write-Host "3. Testing Invalid Login..." -ForegroundColor Yellow
$invalidLoginPayload = @{
    username = "testuser"
    password = "wrongpassword"
} | ConvertTo-Json

try {
    $invalidResponse = Invoke-RestMethod -Uri "http://localhost:8085/api/auth/login" `
        -Method Post `
        -Body $invalidLoginPayload `
        -ContentType "application/json"
    
    Write-Host "❌ Should have failed but didn't!" -ForegroundColor Red
} catch {
    Write-Host "✅ Correctly rejected invalid credentials" -ForegroundColor Green
    Write-Host ""
}

# 4. Test Refresh Token
if ($refreshToken) {
    Write-Host "4. Testing Refresh Token..." -ForegroundColor Yellow
    $refreshPayload = @{
        refreshToken = $refreshToken
    } | ConvertTo-Json
    
    try {
        $refreshResponse = Invoke-RestMethod -Uri "http://localhost:8085/api/auth/refresh" `
            -Method Post `
            -Body $refreshPayload `
            -ContentType "application/json"
        
        Write-Host "✅ Token refresh successful!" -ForegroundColor Green
        Write-Host "   New Access Token received" -ForegroundColor White
        Write-Host ""
        
        $accessToken = $refreshResponse.accessToken
    } catch {
        Write-Host "❌ Token refresh failed: $_" -ForegroundColor Red
        Write-Host ""
    }
}

# 5. Test accessing protected endpoint WITHOUT token (should fail)
Write-Host "5. Testing Protected Endpoint WITHOUT Token..." -ForegroundColor Yellow
try {
    $noTokenResponse = Invoke-RestMethod -Uri "http://localhost:8082/api/test/events/publish" `
        -Method Post `
        -Body '{"id":"test","title":"Test Event","date":"2026-06-15T20:00:00","availableSeats":100}' `
        -ContentType "application/json"
    
    Write-Host "❌ Should have been blocked but wasn't!" -ForegroundColor Red
} catch {
    if ($_.Exception.Response.StatusCode -eq 401 -or $_.Exception.Response.StatusCode -eq 403) {
        Write-Host "✅ Correctly blocked unauthorized access (401/403)" -ForegroundColor Green
        Write-Host ""
    } else {
        Write-Host "⚠️  Got unexpected error: $($_.Exception.Response.StatusCode)" -ForegroundColor Yellow
        Write-Host ""
    }
}

# 6. Test accessing protected endpoint WITH token
if ($accessToken) {
    Write-Host "6. Testing Protected Endpoint WITH Token..." -ForegroundColor Yellow
    $headers = @{
        "Authorization" = "Bearer $accessToken"
    }
    
    $eventPayload = @{
        id = "auth-test-event"
        title = "Authenticated Test Event"
        date = "2026-07-01T20:00:00"
        availableSeats = 500
    } | ConvertTo-Json
    
    try {
        $protectedResponse = Invoke-RestMethod -Uri "http://localhost:8082/api/test/events/publish" `
            -Method Post `
            -Headers $headers `
            -Body $eventPayload `
            -ContentType "application/json"
        
        Write-Host "✅ Successfully accessed protected endpoint with JWT!" -ForegroundColor Green
        Write-Host "   Response: $protectedResponse" -ForegroundColor White
        Write-Host ""
    } catch {
        Write-Host "❌ Failed to access with token: $_" -ForegroundColor Red
        Write-Host ""
    }
}

Write-Host "=== Authentication Tests Complete ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "Summary:" -ForegroundColor Yellow
Write-Host "  ✅ = Test passed" -ForegroundColor Green
Write-Host "  ❌ = Test failed" -ForegroundColor Red
Write-Host "  ⚠️  = Unexpected result" -ForegroundColor Yellow
