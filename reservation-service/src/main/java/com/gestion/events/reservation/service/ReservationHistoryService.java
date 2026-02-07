package com.gestion.events.reservation.service;

import com.gestion.events.reservation.entity.ReservationHistory;
import com.gestion.events.reservation.repository.ReservationHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing reservation history and audit trail.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationHistoryService {

    private final ReservationHistoryRepository historyRepository;

    /**
     * Record a history entry for reservation creation.
     *
     * @param reservationId reservation ID
     * @param eventId       event ID
     * @param userId        user ID
     * @param createdBy     who created the reservation
     * @return created history entry
     */
    @Transactional
    public ReservationHistory recordCreation(UUID reservationId, Long eventId, UUID userId, String createdBy) {
        log.info("Recording creation history for reservation {}", reservationId);

        ReservationHistory history = ReservationHistory.forCreation(reservationId, eventId, userId, createdBy);
        return historyRepository.save(history);
    }

    /**
     * Record a history entry for status change.
     *
     * @param reservationId reservation ID
     * @param eventId       event ID
     * @param userId        user ID
     * @param oldStatus     previous status
     * @param newStatus     new status
     * @param changedBy     who made the change
     * @param reason        reason for change
     * @return created history entry
     */
    @Transactional
    public ReservationHistory recordStatusChange(UUID reservationId, Long eventId, UUID userId,
            String oldStatus, String newStatus,
            String changedBy, String reason) {
        log.info("Recording status change for reservation {}: {} -> {}", reservationId, oldStatus, newStatus);

        ReservationHistory history = ReservationHistory.forStatusChange(
                reservationId, eventId, userId, oldStatus, newStatus, changedBy, reason);
        return historyRepository.save(history);
    }

    /**
     * Record a custom action.
     *
     * @param reservationId reservation ID
     * @param eventId       event ID
     * @param userId        user ID
     * @param action        action performed
     * @param changedBy     who performed the action
     * @param reason        reason for action
     * @return created history entry
     */
    @Transactional
    public ReservationHistory recordAction(UUID reservationId, Long eventId, UUID userId,
            String action, String changedBy, String reason) {
        log.info("Recording action '{}' for reservation {}", action, reservationId);

        ReservationHistory history = ReservationHistory.builder()
                .reservationId(reservationId)
                .eventId(eventId)
                .userId(userId)
                .action(action)
                .changedBy(changedBy)
                .changeReason(reason)
                .build();

        return historyRepository.save(history);
    }

    /**
     * Get full history for a reservation.
     *
     * @param reservationId reservation ID
     * @return list of history entries
     */
    public List<ReservationHistory> getReservationHistory(UUID reservationId) {
        return historyRepository.findByReservationIdOrderByCreatedAtDesc(reservationId);
    }

    /**
     * Get history for a user's reservations.
     *
     * @param userId user ID
     * @return list of history entries
     */
    public List<ReservationHistory> getUserHistory(UUID userId) {
        return historyRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Get history for an event.
     *
     * @param eventId event ID
     * @return list of history entries
     */
    public List<ReservationHistory> getEventHistory(Long eventId) {
        return historyRepository.findByEventIdOrderByCreatedAtDesc(eventId);
    }

    /**
     * Get history entries within a date range.
     *
     * @param startDate start date
     * @param endDate   end date
     * @return list of history entries
     */
    public List<ReservationHistory> getHistoryByDateRange(Instant startDate, Instant endDate) {
        return historyRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(startDate, endDate);
    }

    /**
     * Get the most recent history entry for a reservation.
     *
     * @param reservationId reservation ID
     * @return most recent history entry, or null
     */
    public ReservationHistory getMostRecentEntry(UUID reservationId) {
        return historyRepository.findMostRecentByReservationId(reservationId);
    }

    /**
     * Count history entries for a reservation.
     *
     * @param reservationId reservation ID
     * @return count of entries
     */
    public Long countEntries(UUID reservationId) {
        return historyRepository.countByReservationId(reservationId);
    }
}
