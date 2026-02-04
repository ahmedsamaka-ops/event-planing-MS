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
public class EventSearchDTO {
    private String titre;
    private EventCategory categorie;
    private String lieu;
    private LocalDateTime dateDebutMin;
    private LocalDateTime dateDebutMax;
    private Double prixMin;
    private Double prixMax;
}
