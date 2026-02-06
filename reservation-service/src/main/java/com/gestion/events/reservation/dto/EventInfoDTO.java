package com.gestion.events.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour recevoir les informations d'un événement depuis le Service Event.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventInfoDTO {

    private UUID id;
    private String title;
    private String description;
    private LocalDateTime date;
    private String location;
    private Integer availableSeats;
    private Integer totalSeats;
    private BigDecimal price;
    private String status;
}
