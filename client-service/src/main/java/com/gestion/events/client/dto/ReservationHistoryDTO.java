package com.gestion.events.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour l'historique des réservations d'un client
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationHistoryDTO {

    private UUID id;
    private UUID eventId;
    private String eventName;
    private String status;
    private Integer numberOfTickets;
    private Double totalPrice;
    private LocalDateTime reservationDate;
    private LocalDateTime eventDate;
    private String eventLocation;
}
