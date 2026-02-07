package com.gestion.events.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationHistoryDTO {
    private UUID id;
    private Long eventId;
    private String eventName; // To be populated if possible, or key info
    private Integer nombrePlaces;
    private LocalDateTime dateReservation;
    private String status;
    private BigDecimal prixTotal;
    private LocalDateTime createdAt;
}
