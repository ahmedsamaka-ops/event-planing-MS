package com.gestion.events.reservation.dto;

import java.util.UUID;

public record ReservationConfirmedEvent(
    UUID reservationId,
    UUID clientId,
    UUID eventId,
    String status
) {}
