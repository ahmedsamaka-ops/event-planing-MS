package com.gestion.events.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour les événements Kafka de confirmation de réservation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationConfirmedEvent {

    private UUID reservationId;
    private UUID userId;
    private UUID eventId;
    private Integer nombrePlaces;
    private BigDecimal prixTotal;
    private String status;
    private LocalDateTime timestamp;
    private String eventType;
}
