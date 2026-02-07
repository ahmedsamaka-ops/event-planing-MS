package com.gestion.events.reservation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité JPA représentant une réservation dans le système.
 * Gère les informations de réservation entre un client et un événement.
 */
@Entity
@Table(name = "reservations", indexes = {
        @Index(name = "idx_reservation_user_id", columnList = "user_id"),
        @Index(name = "idx_reservation_event_id", columnList = "event_id"),
        @Index(name = "idx_reservation_status", columnList = "status"),
        @Index(name = "idx_reservation_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull(message = "L'ID utilisateur est obligatoire")
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @NotNull(message = "L'ID événement est obligatoire")
    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @NotNull(message = "Le nombre de places est obligatoire")
    @Positive(message = "Le nombre de places doit être positif")
    @Min(value = 1, message = "Le nombre de places minimum est 1")
    @Column(name = "nombre_places", nullable = false)
    private Integer nombrePlaces;

    @NotNull(message = "La date de réservation est obligatoire")
    @Column(name = "date_reservation", nullable = false)
    private LocalDateTime dateReservation;

    @NotNull(message = "Le statut est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReservationStatus status;

    @NotNull(message = "Le prix total est obligatoire")
    @Column(name = "prix_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixTotal;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Clé d'idempotence pour éviter les doublons de réservation
     */
    @Column(name = "idempotency_key", unique = true, length = 100)
    private String idempotencyKey;

    /**
     * Version pour gestion optimiste des transactions
     */
    @Version
    @Column(name = "version")
    private Long version;

    /**
     * Identifiant de la transaction Saga pour les transactions distribuées
     */
    @Column(name = "saga_id", length = 50)
    private String sagaId;

    /**
     * État de la transaction Saga
     */
    @Column(name = "saga_status", length = 20)
    private String sagaStatus;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.dateReservation == null) {
            this.dateReservation = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = ReservationStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Vérifie si la réservation peut être modifiée
     */
    public boolean isModifiable() {
        return this.status == ReservationStatus.PENDING || this.status == ReservationStatus.CONFIRMED;
    }

    /**
     * Vérifie si la réservation peut être annulée
     */
    public boolean isCancellable() {
        return this.status == ReservationStatus.PENDING || this.status == ReservationStatus.CONFIRMED;
    }

    /**
     * Vérifie si la réservation est expirée (PENDING depuis plus de 24h)
     */
    public boolean isExpired() {
        if (this.status != ReservationStatus.PENDING) {
            return false;
        }
        return this.createdAt.plusHours(24).isBefore(LocalDateTime.now());
    }
}
