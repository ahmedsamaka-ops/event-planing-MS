package com.gestion.events.event.dto;

import java.time.LocalDateTime;

public record AvailabilityChangedEvent(
        Long eventId,
        Integer placesDisponibles,
        String status, // AVAILABLE, SOLD_OUT, LIMITED
        LocalDateTime timestamp) {
}
