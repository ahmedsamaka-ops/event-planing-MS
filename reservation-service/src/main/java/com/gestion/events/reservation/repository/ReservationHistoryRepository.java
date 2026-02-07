package com.gestion.events.reservation.repository;

import com.gestion.events.reservation.entity.ReservationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository interface for ReservationHistory entity.
 * Provides CRUD operations and custom queries for reservation audit trail.
 */
@Repository
public interface ReservationHistoryRepository extends JpaRepository<ReservationHistory, UUID> {

    /**
     * Find all history entries for a specific reservation, ordered by creation
     * date.
     *
     * @param reservationId the reservation ID
     * @return list of history entries
     */
    List<ReservationHistory> findByReservationIdOrderByCreatedAtDesc(UUID reservationId);

    /**
     * Find all history entries for a specific user.
     *
     * @param userId the user ID
     * @return list of history entries
     */
    List<ReservationHistory> findByUserIdOrderByCreatedAtDesc(UUID userId);

    /**
     * Find history entries by action type.
     *
     * @param action the action type (e.g., "CREATED", "CANCELLED")
     * @return list of history entries
     */
    List<ReservationHistory> findByActionOrderByCreatedAtDesc(String action);

    /**
     * Find history entries for a specific event.
     *
     * @param eventId the event ID
     * @return list of history entries
     */
    List<ReservationHistory> findByEventIdOrderByCreatedAtDesc(Long eventId);

    /**
     * Find history entries within a date range.
     *
     * @param startDate start of date range
     * @param endDate   end of date range
     * @return list of history entries
     */
    List<ReservationHistory> findByCreatedAtBetweenOrderByCreatedAtDesc(Instant startDate, Instant endDate);

    /**
     * Find history entries for a reservation and action type.
     *
     * @param reservationId the reservation ID
     * @param action        the action type
     * @return list of history entries
     */
    List<ReservationHistory> findByReservationIdAndAction(UUID reservationId, String action);

    /**
     * Count history entries for a reservation.
     *
     * @param reservationId the reservation ID
     * @return count of history entries
     */
    Long countByReservationId(UUID reservationId);

    /**
     * Find the most recent history entry for a reservation.
     *
     * @param reservationId the reservation ID
     * @return the most recent history entry, or null if none exists
     */
    @Query("SELECT h FROM ReservationHistory h WHERE h.reservationId = :reservationId " +
            "ORDER BY h.createdAt DESC LIMIT 1")
    ReservationHistory findMostRecentByReservationId(@Param("reservationId") UUID reservationId);
}
