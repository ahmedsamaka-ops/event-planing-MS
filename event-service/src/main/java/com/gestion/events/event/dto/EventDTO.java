package com.gestion.events.event.dto;

import com.gestion.events.event.model.EventCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventDTO {
    private Long id;
    private String titre;
    private String description;
    private EventCategory categorie;
    private String lieu;
    private String region;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private Double prix;
    private Integer placesDisponibles;
    private Integer placesTotales;
    private String managerId;
}
