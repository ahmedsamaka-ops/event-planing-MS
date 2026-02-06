package com.gestion.events.reservation.dto;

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
    private UUID eventId;
    private Integer nombrePlaces;
    private BigDecimal prixTotal;
    private String status;
    private LocalDateTime dateReservation;
    private LocalDateTime timestamp;
    private String eventType;
    
    public static ReservationCreatedEvent from(ReservationResponseDTO reservation) {
        return ReservationCreatedEvent.builder()
                .reservationId(reservation.getId())
                .userId(reservation.getUserId())
                .eventId(reservation.getEventId())
                .nombrePlaces(reservation.getNombrePlaces())
                .prixTotal(reservation.getPrixTotal())
                .status(reservation.getStatus().name())
                .dateReservation(reservation.getDateReservation())
                .timestamp(LocalDateTime.now())
                .eventType("RESERVATION_CREATED")
                .build();
    }
}
