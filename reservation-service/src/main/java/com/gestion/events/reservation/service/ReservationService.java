package com.gestion.events.reservation.service;

import com.gestion.events.reservation.dto.*;
import com.gestion.events.reservation.entity.ReservationStatus;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * Interface du service de gestion des réservations.
 */
public interface ReservationService {

    /**
     * Crée une nouvelle réservation.
     *
     * @param dto    DTO de création
     * @param userId ID de l'utilisateur
     * @return Réservation créée
     */
    ReservationResponseDTO createReservation(ReservationCreateDTO dto, UUID userId);

    /**
     * Récupère une réservation par son ID.
     *
     * @param id ID de la réservation
     * @return Réservation trouvée
     */
    ReservationResponseDTO getReservationById(UUID id);

    /**
     * Met à jour une réservation.
     *
     * @param id     ID de la réservation
     * @param dto    DTO de mise à jour
     * @param userId ID de l'utilisateur (pour vérification des droits)
     * @return Réservation mise à jour
     */
    ReservationResponseDTO updateReservation(UUID id, ReservationUpdateDTO dto, UUID userId);

    /**
     * Annule une réservation.
     *
     * @param id     ID de la réservation
     * @param userId ID de l'utilisateur (pour vérification des droits)
     * @param reason Raison de l'annulation
     */
    void cancelReservation(UUID id, UUID userId, String reason);

    /**
     * Confirme une réservation.
     *
     * @param id ID de la réservation
     * @return Réservation confirmée
     */
    ReservationResponseDTO confirmReservation(UUID id);

    /**
     * Récupère toutes les réservations d'un utilisateur.
     *
     * @param userId   ID de l'utilisateur
     * @param pageable Pagination
     * @return Page de réservations
     */
    PageResponseDTO<ReservationResponseDTO> getReservationsByUserId(UUID userId, Pageable pageable);

    /**
     * Récupère toutes les réservations pour un événement.
     *
     * @param eventId  ID de l'événement
     * @param pageable Pagination
     * @return Page de réservations
     */
    PageResponseDTO<ReservationResponseDTO> getReservationsByEventId(Long eventId, Pageable pageable);

    /**
     * Récupère toutes les réservations par statut.
     *
     * @param status   Statut recherché
     * @param pageable Pagination
     * @return Page de réservations
     */
    PageResponseDTO<ReservationResponseDTO> getReservationsByStatus(ReservationStatus status, Pageable pageable);

    /**
     * Recherche avancée de réservations.
     *
     * @param userId   ID utilisateur (optionnel)
     * @param eventId  ID événement (optionnel)
     * @param status   Statut (optionnel)
     * @param pageable Pagination
     * @return Page de réservations
     */
    PageResponseDTO<ReservationResponseDTO> searchReservations(
            UUID userId, Long eventId, ReservationStatus status, Pageable pageable);

    /**
     * Récupère les réservations expirées.
     *
     * @return Liste des réservations expirées
     */
    List<ReservationResponseDTO> getExpiredReservations();

    /**
     * Expire une réservation (appelé par le job batch).
     *
     * @param id ID de la réservation
     */
    void expireReservation(UUID id);

    /**
     * Vérifie si une réservation existe avec cette clé d'idempotence.
     *
     * @param idempotencyKey Clé d'idempotence
     * @return Réservation existante ou null
     */
    ReservationResponseDTO findByIdempotencyKey(String idempotencyKey);

    /**
     * Compte le nombre de réservations confirmées pour un événement.
     *
     * @param eventId ID de l'événement
     * @return Nombre de réservations confirmées
     */
    long countConfirmedReservations(Long eventId);

    /**
     * Récupère les statistiques de réservation pour un événement (par jour).
     *
     * @param eventId ID de l'événement
     * @return Map date -> nombre de réservations
     */
    java.util.Map<java.time.LocalDate, Long> getReservationStats(Long eventId);
}
