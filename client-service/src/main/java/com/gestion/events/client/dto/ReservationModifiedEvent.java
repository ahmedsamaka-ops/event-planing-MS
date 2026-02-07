package com.gestion.events.client.dto;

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
    private Long eventId;
    private Integer ancienNombrePlaces;
    private Integer nouveauNombrePlaces;
    private String status;
    private LocalDateTime timestamp;
    private String eventType;
}
