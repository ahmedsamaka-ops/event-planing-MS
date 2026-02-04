package com.gestion.events.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventStatisticsDTO {
    private Long eventId;
    private String eventTitle;
    private Long viewCount;
    private Long reservationCount;
    private Double occupancyRate; // Taux de remplissage
    private Double revenue;
    private Double conversionRate; // Reservations / Views
    private Map<LocalDate, Long> reservationsOverTime; // Pour le graphique
}
