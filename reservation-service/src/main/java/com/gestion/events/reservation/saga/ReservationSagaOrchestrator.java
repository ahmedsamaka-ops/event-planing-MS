package com.gestion.events.reservation.saga;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.dto.*;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.exception.*;
import com.gestion.events.reservation.mapper.ReservationMapper;
import com.gestion.events.reservation.producer.ReservationEventPublisher;
import com.gestion.events.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Orchestrateur Saga pour la création de réservation.
 * Implémente le pattern Saga Orchestration pour les transactions distribuées.
 * 
 * Étapes de la transaction:
 * 1. Vérifier la disponibilité des places (Event Service)
 * 2. Réserver les places (Event Service)
 * 3. Créer la réservation locale (Reservation Service)
 * 4. Publier l'événement (Kafka)
 * 
 * Compensation (rollback) en cas d'échec:
 * - Libérer les places réservées
 * - Supprimer la réservation locale si créée
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationSagaOrchestrator {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final EventServiceClient eventServiceClient;
    private final ReservationEventPublisher eventPublisher;

    private static final String STEP_CHECK_AVAILABILITY = "CHECK_AVAILABILITY";
    private static final String STEP_RESERVE_SEATS = "RESERVE_SEATS";
    private static final String STEP_CREATE_RESERVATION = "CREATE_RESERVATION";
    private static final String STEP_PUBLISH_EVENT = "PUBLISH_EVENT";

    /**
     * Exécute la saga de création de réservation.
     *
     * @param dto DTO de création
     * @param userId ID de l'utilisateur
     * @return Réservation créée
     * @throws SagaTransactionException si la transaction échoue
     */
    @Transactional
    public ReservationResponseDTO executeCreateReservationSaga(ReservationCreateDTO dto, UUID userId) {
        SagaContext context = SagaContext.create(userId, dto.getEventId(), dto.getNombrePlaces());
        
        log.info("🎭 Démarrage Saga [{}] - Création réservation pour user {} event {}", 
                context.getSagaId(), userId, dto.getEventId());

        try {
            // Étape 1: Vérifier la disponibilité
            EventInfoDTO eventInfo = stepCheckAvailability(context, dto);
            
            // Étape 2: Réserver les places
            stepReserveSeats(context, dto);
            
            // Étape 3: Créer la réservation locale
            Reservation reservation = stepCreateReservation(context, dto, userId, eventInfo);
            
            // Étape 4: Publier l'événement Kafka
            ReservationResponseDTO response = stepPublishEvent(context, reservation);
            
            // Saga complétée avec succès
            context.complete();
            log.info("✅ Saga [{}] complétée avec succès - Réservation {}", 
                    context.getSagaId(), reservation.getId());
            
            return response;

        } catch (Exception ex) {
            log.error("❌ Saga [{}] échouée à l'étape [{}]: {}", 
                    context.getSagaId(), context.getFailedStep(), ex.getMessage());
            
            // Exécuter la compensation
            compensate(context);
            
            throw new SagaTransactionException(
                    ex.getMessage(), 
                    context.getSagaId(), 
                    context.getFailedStep(), 
                    ex);
        }
    }

    /**
     * Étape 1: Vérifier la disponibilité des places.
     */
    private EventInfoDTO stepCheckAvailability(SagaContext context, ReservationCreateDTO dto) {
        context.setStatus(SagaStatus.CHECKING_AVAILABILITY);
        
        log.debug("📋 Saga [{}] - Étape 1: Vérification disponibilité", context.getSagaId());
        
        try {
            EventInfoDTO eventInfo = eventServiceClient.getEventInfo(dto.getEventId());
            
            if (eventInfo.getAvailableSeats() == null || 
                eventInfo.getAvailableSeats() < dto.getNombrePlaces()) {
                throw new InsufficientSeatsException(
                        dto.getNombrePlaces(), 
                        eventInfo.getAvailableSeats() != null ? eventInfo.getAvailableSeats() : 0);
            }
            
            context.setAvailabilityChecked(true);
            context.addStep(STEP_CHECK_AVAILABILITY, true, 
                    "Places disponibles: " + eventInfo.getAvailableSeats());
            
            log.debug("✅ Saga [{}] - Disponibilité vérifiée: {} places disponibles", 
                    context.getSagaId(), eventInfo.getAvailableSeats());
            
            return eventInfo;
            
        } catch (InsufficientSeatsException ex) {
            context.fail(STEP_CHECK_AVAILABILITY, ex.getMessage());
            throw ex;
        } catch (EventServiceUnavailableException ex) {
            context.fail(STEP_CHECK_AVAILABILITY, "Service événements indisponible");
            throw ex;
        }
    }

    /**
     * Étape 2: Réserver les places dans le service événement.
     */
    private void stepReserveSeats(SagaContext context, ReservationCreateDTO dto) {
        context.setStatus(SagaStatus.SEATS_RESERVED);
        
        log.debug("📋 Saga [{}] - Étape 2: Réservation des places", context.getSagaId());
        
        try {
            boolean reserved = eventServiceClient.reserveSeats(dto.getEventId(), dto.getNombrePlaces());
            
            if (!reserved) {
                throw new InsufficientSeatsException("Impossible de réserver les places");
            }
            
            context.setSeatsReserved(true);
            context.addStep(STEP_RESERVE_SEATS, true, 
                    dto.getNombrePlaces() + " places réservées");
            
            log.debug("✅ Saga [{}] - {} places réservées", 
                    context.getSagaId(), dto.getNombrePlaces());
            
        } catch (Exception ex) {
            context.fail(STEP_RESERVE_SEATS, ex.getMessage());
            throw ex;
        }
    }

    /**
     * Étape 3: Créer la réservation locale.
     */
    private Reservation stepCreateReservation(
            SagaContext context, 
            ReservationCreateDTO dto, 
            UUID userId,
            EventInfoDTO eventInfo) {
        
        context.setStatus(SagaStatus.RESERVATION_CREATED);
        
        log.debug("📋 Saga [{}] - Étape 3: Création réservation locale", context.getSagaId());
        
        try {
            // Calculer le prix total
            BigDecimal prixUnitaire = eventInfo.getPrice() != null ? eventInfo.getPrice() : BigDecimal.ZERO;
            if (dto.getPrixUnitaire() != null) {
                prixUnitaire = dto.getPrixUnitaire();
            }
            BigDecimal prixTotal = prixUnitaire.multiply(BigDecimal.valueOf(dto.getNombrePlaces()));
            
            // Créer l'entité
            Reservation reservation = reservationMapper.toEntity(dto, userId, prixTotal);
            reservation.setSagaId(context.getSagaId());
            reservation.setSagaStatus(SagaStatus.RESERVATION_CREATED.name());
            
            // Générer clé d'idempotence si non fournie
            if (reservation.getIdempotencyKey() == null) {
                reservation.setIdempotencyKey(generateIdempotencyKey(userId, dto.getEventId()));
            }
            
            // Sauvegarder
            Reservation saved = reservationRepository.save(reservation);
            
            context.setReservationId(saved.getId());
            context.setReservationCreated(true);
            context.addStep(STEP_CREATE_RESERVATION, true, 
                    "Réservation créée: " + saved.getId());
            
            log.debug("✅ Saga [{}] - Réservation {} créée", 
                    context.getSagaId(), saved.getId());
            
            return saved;
            
        } catch (Exception ex) {
            context.fail(STEP_CREATE_RESERVATION, ex.getMessage());
            throw ex;
        }
    }

    /**
     * Étape 4: Publier l'événement Kafka.
     */
    private ReservationResponseDTO stepPublishEvent(SagaContext context, Reservation reservation) {
        log.debug("📋 Saga [{}] - Étape 4: Publication événement Kafka", context.getSagaId());
        
        try {
            ReservationResponseDTO response = reservationMapper.toResponseDTO(reservation);
            
            eventPublisher.publishReservationCreated(response);
            
            // Mettre à jour le statut Saga dans la réservation
            reservation.setSagaStatus(SagaStatus.COMPLETED.name());
            reservationRepository.save(reservation);
            
            context.setNotificationSent(true);
            context.addStep(STEP_PUBLISH_EVENT, true, "Événement publié sur Kafka");
            
            log.debug("✅ Saga [{}] - Événement publié", context.getSagaId());
            
            return response;
            
        } catch (Exception ex) {
            // L'événement Kafka est optionnel, on continue même en cas d'échec
            log.warn("⚠️ Saga [{}] - Échec publication Kafka (non bloquant): {}", 
                    context.getSagaId(), ex.getMessage());
            context.addStep(STEP_PUBLISH_EVENT, false, 
                    "Publication Kafka échouée: " + ex.getMessage());
            
            return reservationMapper.toResponseDTO(reservation);
        }
    }

    /**
     * Exécute la compensation (rollback) en cas d'échec.
     */
    private void compensate(SagaContext context) {
        log.warn("🔄 Saga [{}] - Démarrage compensation", context.getSagaId());
        context.setStatus(SagaStatus.COMPENSATING);

        // Compenser dans l'ordre inverse
        
        // 1. Supprimer la réservation locale si créée
        if (context.isReservationCreated() && context.getReservationId() != null) {
            try {
                reservationRepository.deleteById(context.getReservationId());
                log.info("🔄 Saga [{}] - Réservation {} supprimée", 
                        context.getSagaId(), context.getReservationId());
            } catch (Exception ex) {
                log.error("❌ Saga [{}] - Échec suppression réservation: {}", 
                        context.getSagaId(), ex.getMessage());
            }
        }

        // 2. Libérer les places si réservées
        if (context.isSeatsReserved()) {
            try {
                eventServiceClient.releaseSeats(context.getEventId(), context.getNombrePlaces());
                log.info("🔄 Saga [{}] - {} places libérées pour l'événement {}", 
                        context.getSagaId(), context.getNombrePlaces(), context.getEventId());
            } catch (Exception ex) {
                log.error("❌ Saga [{}] - Échec libération places: {}", 
                        context.getSagaId(), ex.getMessage());
            }
        }

        context.setStatus(SagaStatus.CANCELLED);
        log.info("🔄 Saga [{}] - Compensation terminée", context.getSagaId());
    }

    /**
     * Génère une clé d'idempotence unique.
     */
    private String generateIdempotencyKey(UUID userId, UUID eventId) {
        return String.format("res-%s-%s-%d", 
                userId.toString().substring(0, 8), 
                eventId.toString().substring(0, 8),
                System.currentTimeMillis());
    }
}
