package com.gestion.events.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour les événements Kafka d'expiration de réservation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationExpiredEvent {

    private UUID reservationId;
    private UUID userId;
    private Long eventId;
    private Integer nombrePlacesLiberees;
    private LocalDateTime timestamp;
    private String eventType;
}
