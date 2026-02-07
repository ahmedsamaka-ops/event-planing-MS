package com.gestion.events.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour les événements Kafka de création de réservation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationCreatedEvent {

    private UUID reservationId;
    private UUID userId;
    private Long eventId;
    private Integer nombrePlaces;
    private BigDecimal prixTotal;
    private String status;
    private LocalDateTime dateReservation;
    private LocalDateTime timestamp;
    private String eventType;
}
