package com.gestion.events.reservation.service.impl;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.dto.*;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.exception.*;
import com.gestion.events.reservation.mapper.ReservationMapper;
import com.gestion.events.reservation.producer.ReservationEventPublisher;
import com.gestion.events.reservation.repository.ReservationRepository;
import com.gestion.events.reservation.service.ReservationService;
import com.gestion.events.reservation.service.ReservationHistoryService;
import com.gestion.events.reservation.saga.ReservationSagaOrchestrator;
import io.micrometer.observation.annotation.Observed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implémentation du service de gestion des réservations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final EventServiceClient eventServiceClient;
    private final ReservationEventPublisher eventPublisher;
    private final ReservationSagaOrchestrator sagaOrchestrator;
    private final ReservationHistoryService historyService;

    @Override
    @Observed(name = "reservation.create", contextualName = "create-reservation")
    public ReservationResponseDTO createReservation(ReservationCreateDTO dto, UUID userId) {
        log.info("Création d'une réservation pour l'utilisateur {} et l'événement {}", userId, dto.getEventId());

        // Vérification idempotence
        if (dto.getIdempotencyKey() != null) {
            ReservationResponseDTO existing = findByIdempotencyKey(dto.getIdempotencyKey());
            if (existing != null) {
                log.info("Réservation existante trouvée avec la clé d'idempotence: {}", dto.getIdempotencyKey());
                return existing;
            }
        }

        // Vérifier si l'utilisateur a déjà une réservation active pour cet événement
        boolean hasExistingReservation = reservationRepository.existsByUserIdAndEventIdAndStatusIn(
                userId,
                dto.getEventId(),
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));

        if (hasExistingReservation) {
            throw new DuplicateReservationException(
                    "Vous avez déjà une réservation active pour cet événement");
        }

        // Utiliser le pattern Saga pour la création
        try {
            ReservationResponseDTO response = sagaOrchestrator.executeCreateReservationSaga(dto, userId);

            // Enregistrer l'historique de création
            historyService.recordCreation(
                    response.getId(),
                    dto.getEventId(),
                    userId,
                    "USER:" + userId);

            return response;
        } catch (SagaTransactionException ex) {
            log.error("Échec de la transaction Saga: {}", ex.getMessage());
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    @Observed(name = "reservation.get", contextualName = "get-reservation-by-id")
    public ReservationResponseDTO getReservationById(UUID id) {
        log.debug("Recherche de la réservation avec l'ID: {}", id);

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        ReservationResponseDTO response = reservationMapper.toResponseDTO(reservation);

        // Enrichir avec les informations de l'événement si possible
        try {
            EventInfoDTO event = eventServiceClient.getEventInfo(reservation.getEventId());
            response.setEventTitle(event.getTitle());
            response.setEventDate(event.getDate());
        } catch (EventServiceUnavailableException ex) {
            log.warn("Impossible de récupérer les infos de l'événement: {}", ex.getMessage());
        }

        return response;
    }

    @Override
    @Observed(name = "reservation.update", contextualName = "update-reservation")
    public ReservationResponseDTO updateReservation(UUID id, ReservationUpdateDTO dto, UUID userId) {
        log.info("Mise à jour de la réservation {} par l'utilisateur {}", id, userId);

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        // Vérifier les droits
        if (!reservation.getUserId().equals(userId)) {
            throw new ReservationNotModifiableException("Vous n'êtes pas autorisé à modifier cette réservation");
        }

        // Vérifier si la réservation peut être modifiée
        if (!reservation.isModifiable()) {
            throw new ReservationNotModifiableException(
                    "Cette réservation ne peut plus être modifiée (statut: " + reservation.getStatus() + ")");
        }

        Integer ancienNombrePlaces = reservation.getNombrePlaces();
        Integer nouveauNombrePlaces = dto.getNombrePlaces();

        if (nouveauNombrePlaces != null && !nouveauNombrePlaces.equals(ancienNombrePlaces)) {
            // Calculer la différence de places
            int difference = nouveauNombrePlaces - ancienNombrePlaces;

            if (difference > 0) {
                // Besoin de plus de places
                if (!eventServiceClient.checkAvailability(reservation.getEventId(), difference)) {
                    throw new InsufficientSeatsException(
                            "Pas assez de places disponibles pour cette modification");
                }
                eventServiceClient.reserveSeats(reservation.getEventId(), difference);
            } else if (difference < 0) {
                // Libérer des places
                eventServiceClient.releaseSeats(reservation.getEventId(), Math.abs(difference));
            }

            // Recalculer le prix
            try {
                EventInfoDTO event = eventServiceClient.getEventInfo(reservation.getEventId());
                BigDecimal prixUnitaire = event.getPrice() != null ? event.getPrice() : BigDecimal.ZERO;
                reservation.setPrixTotal(prixUnitaire.multiply(BigDecimal.valueOf(nouveauNombrePlaces)));
            } catch (EventServiceUnavailableException ex) {
                // Garder l'ancien prix ratio
                BigDecimal prixUnitaire = reservation.getPrixTotal()
                        .divide(BigDecimal.valueOf(ancienNombrePlaces), 2, java.math.RoundingMode.HALF_UP);
                reservation.setPrixTotal(prixUnitaire.multiply(BigDecimal.valueOf(nouveauNombrePlaces)));
            }

            reservation.setNombrePlaces(nouveauNombrePlaces);

            // Publier l'événement de modification
            eventPublisher.publishReservationModified(
                    reservation.getId(),
                    reservation.getUserId(),
                    reservation.getEventId(),
                    ancienNombrePlaces,
                    nouveauNombrePlaces,
                    reservation.getStatus().name());

            // Enregistrer l'historique de modification
            historyService.recordAction(
                    reservation.getId(),
                    reservation.getEventId(),
                    userId,
                    "MODIFIED",
                    "USER:" + userId,
                    String.format("Nombre de places modifié: %d -> %d", ancienNombrePlaces, nouveauNombrePlaces));
        }

        Reservation updated = reservationRepository.save(reservation);
        log.info("Réservation {} mise à jour avec succès", id);

        return reservationMapper.toResponseDTO(updated);
    }

    @Override
    @Observed(name = "reservation.cancel", contextualName = "cancel-reservation")
    public void cancelReservation(UUID id, UUID userId, String reason) {
        log.info("Annulation de la réservation {} par l'utilisateur {}", id, userId);

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        // Vérifier les droits (admin peut annuler n'importe quelle réservation)
        if (userId != null && !reservation.getUserId().equals(userId)) {
            throw new ReservationNotModifiableException("Vous n'êtes pas autorisé à annuler cette réservation");
        }

        if (!reservation.isCancellable()) {
            throw new ReservationNotModifiableException(
                    "Cette réservation ne peut plus être annulée (statut: " + reservation.getStatus() + ")");
        }

        // Libérer les places dans le service événement
        try {
            eventServiceClient.releaseSeats(reservation.getEventId(), reservation.getNombrePlaces());
        } catch (EventServiceUnavailableException ex) {
            log.warn("Impossible de libérer les places immédiatement: {}", ex.getMessage());
            // On continue l'annulation, les places seront libérées plus tard
        }

        String oldStatus = reservation.getStatus().name();
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        // Publier l'événement d'annulation
        eventPublisher.publishReservationCancelled(
                reservation.getId(),
                reservation.getUserId(),
                reservation.getEventId(),
                reservation.getNombrePlaces(),
                reason != null ? reason : "Annulation par l'utilisateur");

        // Enregistrer l'historique d'annulation
        historyService.recordStatusChange(
                reservation.getId(),
                reservation.getEventId(),
                reservation.getUserId(),
                oldStatus,
                "CANCELLED",
                userId != null ? "USER:" + userId : "SYSTEM",
                reason != null ? reason : "Annulation par l'utilisateur");

        log.info("Réservation {} annulée avec succès", id);
    }

    @Override
    @Observed(name = "reservation.confirm", contextualName = "confirm-reservation")
    public ReservationResponseDTO confirmReservation(UUID id) {
        log.info("Confirmation de la réservation {}", id);

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ReservationNotModifiableException(
                    "Seules les réservations en attente peuvent être confirmées");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation confirmed = reservationRepository.save(reservation);

        // Publier l'événement de confirmation
        ReservationResponseDTO response = reservationMapper.toResponseDTO(confirmed);
        eventPublisher.publishReservationConfirmed(response);

        log.info("Réservation {} confirmée avec succès", id);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<ReservationResponseDTO> getReservationsByUserId(UUID userId, Pageable pageable) {
        log.debug("Recherche des réservations pour l'utilisateur: {}", userId);

        Page<Reservation> page = reservationRepository.findByUserId(userId, pageable);
        return buildPageResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<ReservationResponseDTO> getReservationsByEventId(Long eventId, Pageable pageable) {
        log.debug("Recherche des réservations pour l'événement: {}", eventId);

        Page<Reservation> page = reservationRepository.findByEventId(eventId, pageable);
        return buildPageResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<ReservationResponseDTO> getReservationsByStatus(ReservationStatus status,
            Pageable pageable) {
        log.debug("Recherche des réservations avec le statut: {}", status);

        Page<Reservation> page = reservationRepository.findByStatus(status, pageable);
        return buildPageResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<ReservationResponseDTO> searchReservations(
            UUID userId, Long eventId, ReservationStatus status, Pageable pageable) {
        log.debug("Recherche avancée de réservations");

        Page<Reservation> page = reservationRepository.searchReservations(
                userId, eventId, status, null, null, pageable);
        return buildPageResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> getExpiredReservations() {
        LocalDateTime expirationTime = LocalDateTime.now().minusHours(24);
        List<Reservation> expired = reservationRepository.findExpiredReservations(expirationTime);

        return expired.stream()
                .map(reservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void expireReservation(UUID id) {
        log.info("Expiration de la réservation {}", id);

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException(id));

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            log.warn("La réservation {} n'est pas en attente, impossible de l'expirer", id);
            return;
        }

        // Libérer les places
        try {
            eventServiceClient.releaseSeats(reservation.getEventId(), reservation.getNombrePlaces());
        } catch (EventServiceUnavailableException ex) {
            log.warn("Impossible de libérer les places lors de l'expiration: {}", ex.getMessage());
        }

        reservation.setStatus(ReservationStatus.EXPIRED);
        reservationRepository.save(reservation);

        // Publier l'événement d'expiration
        eventPublisher.publishReservationExpired(
                reservation.getId(),
                reservation.getUserId(),
                reservation.getEventId(),
                reservation.getNombrePlaces());

        log.info("Réservation {} expirée", id);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO findByIdempotencyKey(String idempotencyKey) {
        return reservationRepository.findByIdempotencyKey(idempotencyKey)
                .map(reservationMapper::toResponseDTO)
                .orElse(null);
    }

    /**
     * Construit une réponse paginée à partir d'une page d'entités.
     */
    private PageResponseDTO<ReservationResponseDTO> buildPageResponse(Page<Reservation> page) {
        List<ReservationResponseDTO> content = reservationMapper.toResponseDTOList(page);

        return PageResponseDTO.<ReservationResponseDTO>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public long countConfirmedReservations(Long eventId) {
        return reservationRepository.countByEventIdAndStatus(eventId, ReservationStatus.CONFIRMED);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Map<java.time.LocalDate, Long> getReservationStats(Long eventId) {
        // Récupérer toutes les réservations pour cet événement
        List<Reservation> reservations = reservationRepository.findByEventId(eventId);

        // Grouper par date de création et compter
        return reservations.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getCreatedAt().toLocalDate(),
                        Collectors.counting()));
    }
}
