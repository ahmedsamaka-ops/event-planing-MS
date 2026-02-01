package com.gestion.events.reservation.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record EventCreatedEvent(
    UUID id,
    String title,
    LocalDateTime date,
    Integer availableSeats
) {}
