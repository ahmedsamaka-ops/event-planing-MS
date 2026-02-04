package com.gestion.events.event.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "offers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Offer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_event", nullable = false)
    private Long idEvent;

    @Column(name = "prix_promo")
    private Double prixPromo;

    @Column(name = "date_expiration")
    private LocalDateTime dateExpiration;
}
