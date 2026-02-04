package com.gestion.events.event.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventCategory categorie;

    @Column(nullable = false)
    private String lieu;

    private String region;

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDateTime dateFin;

    private Double prix;

    @Column(name = "places_disponibles")
    private Integer placesDisponibles;

    @Column(name = "places_totales")
    private Integer placesTotales;

    @Column(name = "manager_id")
    private String managerId;

    @Column(name = "view_count")
    @Builder.Default
    private Long viewCount = 0L;
}
