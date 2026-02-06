package com.gestion.events.reservation.dto;

import com.gestion.events.reservation.entity.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour la réponse contenant les détails d'une réservation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationResponseDTO {

    private UUID id;
    private UUID userId;
    private UUID eventId;
    private Integer nombrePlaces;
    private LocalDateTime dateReservation;
    private ReservationStatus status;
    private BigDecimal prixTotal;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    /**
     * Informations supplémentaires sur l'événement (chargées lors de la réponse)
     */
    private String eventTitle;
    private LocalDateTime eventDate;
    
    /**
     * Indique si la réservation peut encore être modifiée
     */
    private boolean modifiable;
    
    /**
     * Indique si la réservation peut être annulée
     */
    private boolean cancellable;
}
