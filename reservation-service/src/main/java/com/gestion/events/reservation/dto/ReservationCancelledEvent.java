package com.gestion.events.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour les événements Kafka d'annulation de réservation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationCancelledEvent {

    private UUID reservationId;
    private UUID userId;
    private UUID eventId;
    private Integer nombrePlacesLiberees;
    private String reason;
    private LocalDateTime timestamp;
    private String eventType;
    
    public static ReservationCancelledEvent create(
            UUID reservationId,
            UUID userId,
            UUID eventId,
            Integer nombrePlacesLiberees,
            String reason) {
        return ReservationCancelledEvent.builder()
                .reservationId(reservationId)
                .userId(userId)
                .eventId(eventId)
                .nombrePlacesLiberees(nombrePlacesLiberees)
                .reason(reason)
                .timestamp(LocalDateTime.now())
                .eventType("RESERVATION_CANCELLED")
                .build();
    }
}
