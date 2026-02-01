package com.gestion.events.client.dto;

import java.util.UUID;

public record ReservationConfirmedEvent(
    UUID reservationId,
    UUID clientId,
    UUID eventId,
    String status
) {}
