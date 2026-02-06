package com.gestion.events.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour les événements Kafka de modification de réservation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationModifiedEvent {

    private UUID reservationId;
    private UUID userId;
    private UUID eventId;
    private Integer ancienNombrePlaces;
    private Integer nouveauNombrePlaces;
    private String status;
    private LocalDateTime timestamp;
    private String eventType;
    
    public static ReservationModifiedEvent create(
            UUID reservationId,
            UUID userId,
            UUID eventId,
            Integer ancienNombrePlaces,
            Integer nouveauNombrePlaces,
            String status) {
        return ReservationModifiedEvent.builder()
                .reservationId(reservationId)
                .userId(userId)
                .eventId(eventId)
                .ancienNombrePlaces(ancienNombrePlaces)
                .nouveauNombrePlaces(nouveauNombrePlaces)
                .status(status)
                .timestamp(LocalDateTime.now())
                .eventType("RESERVATION_MODIFIED")
                .build();
    }
}
