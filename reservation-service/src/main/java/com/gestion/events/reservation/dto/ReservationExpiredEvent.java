package com.gestion.events.reservation.dto;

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
    private UUID eventId;
    private Integer nombrePlacesLiberees;
    private LocalDateTime timestamp;
    private String eventType;
    
    public static ReservationExpiredEvent create(
            UUID reservationId,
            UUID userId,
            UUID eventId,
            Integer nombrePlacesLiberees) {
        return ReservationExpiredEvent.builder()
                .reservationId(reservationId)
                .userId(userId)
                .eventId(eventId)
                .nombrePlacesLiberees(nombrePlacesLiberees)
                .timestamp(LocalDateTime.now())
                .eventType("RESERVATION_EXPIRED")
                .build();
    }
}
