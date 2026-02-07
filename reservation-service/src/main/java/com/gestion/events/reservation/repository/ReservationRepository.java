package com.gestion.events.reservation.repository;

import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository JPA pour la gestion des réservations.
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

        /**
         * Trouve toutes les réservations d'un utilisateur.
         */
        List<Reservation> findByUserId(UUID userId);

        /**
         * Trouve toutes les réservations d'un utilisateur avec pagination.
         */
        Page<Reservation> findByUserId(UUID userId, Pageable pageable);

        /**
         * Trouve toutes les réservations pour un événement.
         */
        List<Reservation> findByEventId(Long eventId);

        /**
         * Trouve toutes les réservations pour un événement avec pagination.
         */
        Page<Reservation> findByEventId(Long eventId, Pageable pageable);

        /**
         * Trouve toutes les réservations avec un statut donné.
         */
        List<Reservation> findByStatus(ReservationStatus status);

        /**
         * Trouve toutes les réservations avec un statut donné avec pagination.
         */
        Page<Reservation> findByStatus(ReservationStatus status, Pageable pageable);

        /**
         * Trouve toutes les réservations d'un utilisateur avec un statut donné.
         */
        List<Reservation> findByUserIdAndStatus(UUID userId, ReservationStatus status);

        /**
         * Trouve toutes les réservations d'un événement avec un statut donné.
         */
        List<Reservation> findByEventIdAndStatus(Long eventId, ReservationStatus status);

        /**
         * Trouve une réservation par clé d'idempotence.
         */
        Optional<Reservation> findByIdempotencyKey(String idempotencyKey);

        /**
         * Vérifie si une réservation existe avec cette clé d'idempotence.
         */
        boolean existsByIdempotencyKey(String idempotencyKey);

        /**
         * Trouve toutes les réservations PENDING créées avant une date donnée.
         * Utilisé pour le job batch d'expiration des réservations.
         */
        @Query("SELECT r FROM Reservation r WHERE r.status = :status AND r.createdAt < :beforeDate")
        List<Reservation> findPendingReservationsCreatedBefore(
                        @Param("status") ReservationStatus status,
                        @Param("beforeDate") LocalDateTime beforeDate);

        /**
         * Trouve les réservations expirées (PENDING depuis plus de 24h).
         */
        @Query("SELECT r FROM Reservation r WHERE r.status = 'PENDING' AND r.createdAt < :expirationTime")
        List<Reservation> findExpiredReservations(@Param("expirationTime") LocalDateTime expirationTime);

        /**
         * Compte le nombre de réservations pour un événement avec un statut donné.
         */
        @Query("SELECT COUNT(r) FROM Reservation r WHERE r.eventId = :eventId AND r.status = :status")
        long countByEventIdAndStatus(@Param("eventId") Long eventId, @Param("status") ReservationStatus status);

        /**
         * Calcule le nombre total de places réservées pour un événement (PENDING +
         * CONFIRMED).
         */
        @Query("SELECT COALESCE(SUM(r.nombrePlaces), 0) FROM Reservation r " +
                        "WHERE r.eventId = :eventId AND r.status IN ('PENDING', 'CONFIRMED')")
        Integer sumReservedSeatsForEvent(@Param("eventId") Long eventId);

        /**
         * Trouve les réservations par ID de transaction Saga.
         */
        List<Reservation> findBySagaId(String sagaId);

        /**
         * Recherche avancée de réservations.
         */
        @Query("SELECT r FROM Reservation r WHERE " +
                        "(:userId IS NULL OR r.userId = :userId) AND " +
                        "(:eventId IS NULL OR r.eventId = :eventId) AND " +
                        "(:status IS NULL OR r.status = :status) AND " +
                        "(:fromDate IS NULL OR r.dateReservation >= :fromDate) AND " +
                        "(:toDate IS NULL OR r.dateReservation <= :toDate)")
        Page<Reservation> searchReservations(
                        @Param("userId") UUID userId,
                        @Param("eventId") Long eventId,
                        @Param("status") ReservationStatus status,
                        @Param("fromDate") LocalDateTime fromDate,
                        @Param("toDate") LocalDateTime toDate,
                        Pageable pageable);

        /**
         * Vérifie si un utilisateur a déjà une réservation pour un événement.
         */
        boolean existsByUserIdAndEventIdAndStatusIn(UUID userId, Long eventId, List<ReservationStatus> statuses);
}
