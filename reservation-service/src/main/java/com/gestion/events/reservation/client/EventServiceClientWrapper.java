package com.gestion.events.reservation.client;

import com.gestion.events.reservation.dto.EventInfoDTO;
import com.gestion.events.reservation.exception.EventServiceUnavailableException;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Wrapper avec Resilience4j pour les appels au Service Event.
 * Implémente Circuit Breaker, Retry, Rate Limiter et Bulkhead.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class EventServiceClientWrapper {

    private final EventServiceClient eventServiceClient;

    /**
     * Récupère les informations d'un événement avec protection Resilience4j.
     */
    @CircuitBreaker(name = "eventService", fallbackMethod = "getEventInfoFallback")
    @Retry(name = "eventService")
    @RateLimiter(name = "eventService")
    @Bulkhead(name = "eventService")
    public EventInfoDTO getEventInfo(Long eventId) {
        log.debug("🔄 Appel protégé au service Event pour récupérer l'événement {}", eventId);
        return eventServiceClient.getEventInfo(eventId);
    }

    /**
     * Vérifie la disponibilité des places avec protection Resilience4j.
     */
    @CircuitBreaker(name = "eventService", fallbackMethod = "checkAvailabilityFallback")
    @Retry(name = "eventService")
    @RateLimiter(name = "eventService")
    @Bulkhead(name = "eventService")
    public boolean checkAvailability(Long eventId, int requestedSeats) {
        log.debug("🔄 Vérification disponibilité protégée pour événement {} ({} places)", eventId, requestedSeats);
        return eventServiceClient.checkAvailability(eventId, requestedSeats);
    }

    /**
     * Réserve des places avec protection Resilience4j.
     */
    @CircuitBreaker(name = "eventService", fallbackMethod = "reserveSeatsFallback")
    @Retry(name = "eventService")
    @RateLimiter(name = "eventService")
    @Bulkhead(name = "eventService")
    public boolean reserveSeats(Long eventId, int seats) {
        log.debug("🔄 Réservation protégée de {} places pour événement {}", seats, eventId);
        return eventServiceClient.reserveSeats(eventId, seats);
    }

    /**
     * Libère des places avec protection Resilience4j.
     * Note: Pas de retry pour éviter les libérations multiples.
     */
    @CircuitBreaker(name = "eventService", fallbackMethod = "releaseSeatsFallback")
    @RateLimiter(name = "eventService")
    @Bulkhead(name = "eventService")
    public boolean releaseSeats(Long eventId, int seats) {
        log.debug("🔄 Libération protégée de {} places pour événement {}", seats, eventId);
        return eventServiceClient.releaseSeats(eventId, seats);
    }

    // ============================================
    // FALLBACK METHODS
    // ============================================

    /**
     * Fallback pour getEventInfo - retourne un événement par défaut ou lève une exception.
     */
    private EventInfoDTO getEventInfoFallback(Long eventId, Exception ex) {
        log.error("⚠️ Fallback getEventInfo pour événement {} - Erreur: {}", eventId, ex.getMessage());
        
        // Pour les opérations critiques, on ne peut pas retourner de données fictives
        // On lève une exception pour informer l'appelant
        throw new EventServiceUnavailableException(
                "Service Event temporairement indisponible. Réessayez plus tard.", ex);
    }

    /**
     * Fallback pour checkAvailability - retourne false par sécurité.
     */
    private boolean checkAvailabilityFallback(Long eventId, int requestedSeats, Exception ex) {
        log.error("⚠️ Fallback checkAvailability pour événement {} - Erreur: {}", eventId, ex.getMessage());
        
        // Par sécurité, on considère qu'il n'y a pas de places disponibles
        // pour éviter les sur-réservations
        return false;
    }

    /**
     * Fallback pour reserveSeats - retourne false.
     */
    private boolean reserveSeatsFallback(Long eventId, int seats, Exception ex) {
        log.error("⚠️ Fallback reserveSeats pour événement {} ({} places) - Erreur: {}", 
                eventId, seats, ex.getMessage());
        
        // La réservation a échoué
        return false;
    }

    /**
     * Fallback pour releaseSeats - log l'erreur et retourne false.
     */
    private boolean releaseSeatsFallback(Long eventId, int seats, Exception ex) {
        log.error("⚠️ Fallback releaseSeats pour événement {} ({} places) - Erreur: {}", 
                eventId, seats, ex.getMessage());
        
        // La libération a échoué, les places seront libérées plus tard
        // par un job de réconciliation ou manuellement
        log.warn("⚠️ Les {} places de l'événement {} devront être libérées manuellement", seats, eventId);
        return false;
    }
}
