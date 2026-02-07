package com.gestion.events.reservation.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing the audit history of reservation changes.
 * Tracks all state transitions and modifications to reservations.
 */
@Entity
@Table(name = "reservation_history", indexes = {
        @Index(name = "idx_history_reservation_id", columnList = "reservation_id"),
        @Index(name = "idx_history_user_id", columnList = "user_id"),
        @Index(name = "idx_history_created_at", columnList = "created_at"),
        @Index(name = "idx_history_reservation_date", columnList = "reservation_id, created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    /**
     * ID of the reservation this history entry belongs to.
     */
    @Column(name = "reservation_id", nullable = false)
    private UUID reservationId;

    /**
     * ID of the event (cross-database reference, no FK).
     */
    @Column(name = "event_id", nullable = false)
    private Long eventId;

    /**
     * ID of the user who owns the reservation (cross-database reference, no FK).
     */
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    /**
     * Action performed (CREATED, CONFIRMED, CANCELLED, EXPIRED, MODIFIED).
     */
    @Column(nullable = false, length = 50)
    private String action;

    /**
     * Previous status before the change.
     */
    @Column(name = "old_status", length = 20)
    private String oldStatus;

    /**
     * New status after the change.
     */
    @Column(name = "new_status", length = 20)
    private String newStatus;

    /**
     * User or system component that made the change.
     */
    @Column(name = "changed_by", length = 100)
    private String changedBy;

    /**
     * Reason for the change (e.g., "User requested cancellation").
     */
    @Column(name = "change_reason", columnDefinition = "TEXT")
    private String changeReason;

    /**
     * Timestamp when this history entry was created.
     */
    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Factory method to create a history entry for reservation creation.
     */
    public static ReservationHistory forCreation(UUID reservationId, Long eventId, UUID userId, String createdBy) {
        return ReservationHistory.builder()
                .reservationId(reservationId)
                .eventId(eventId)
                .userId(userId)
                .action("CREATED")
                .newStatus("PENDING")
                .changedBy(createdBy)
                .build();
    }

    /**
     * Factory method to create a history entry for status change.
     */
    public static ReservationHistory forStatusChange(UUID reservationId, Long eventId, UUID userId,
            String oldStatus, String newStatus,
            String changedBy, String reason) {
        return ReservationHistory.builder()
                .reservationId(reservationId)
                .eventId(eventId)
                .userId(userId)
                .action("STATUS_CHANGED")
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedBy(changedBy)
                .changeReason(reason)
                .build();
    }
}
