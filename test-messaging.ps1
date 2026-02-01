# Test Event Creation (Event Service -> Reservation Service)
$eventPayload = @{
    id = "e43b1796-0545-4200-a10f-21789c68096f"
    title = "Concert Coldplay"
    date = "2026-06-15T20:00:00"
    availableSeats = 50000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8082/api/test/events/publish" -Method Post -Body $eventPayload -ContentType "application/json" -Verbose

# Test Reservation Confirmation (Reservation Service -> Client Service)
$reservationPayload = @{
    reservationId = "a1b2c3d4-e5f6-7890-1234-567890abcdef"
    clientId = "f1e2d3c4-b5a6-9788-0123-456789abcdef"
    eventId = "e43b1796-0545-4200-a10f-21789c68096f"
    status = "CONFIRMED"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8083/api/test/reservations/confirm" -Method Post -Body $reservationPayload -ContentType "application/json" -Verbose
