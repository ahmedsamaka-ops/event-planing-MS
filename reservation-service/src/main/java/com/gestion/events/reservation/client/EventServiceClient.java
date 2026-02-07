package com.gestion.events.reservation.client;

import com.gestion.events.reservation.dto.EventInfoDTO;
import com.gestion.events.reservation.exception.EventServiceUnavailableException;
import io.micrometer.observation.annotation.Observed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Client pour communiquer avec le Service Event.
 * Gère les appels HTTP vers le service d'événements.
 */
@Component
@Slf4j
public class EventServiceClient {

    private final RestTemplate restTemplate;
    private final String eventServiceUrl;

    public EventServiceClient(
            RestTemplate restTemplate,
            @Value("${services.event.url:http://localhost:8082}") String eventServiceUrl) {
        this.restTemplate = restTemplate;
        this.eventServiceUrl = eventServiceUrl;
    }

    /**
     * Récupère les informations d'un événement.
     *
     * @param eventId ID de l'événement
     * @return Informations de l'événement
     * @throws EventServiceUnavailableException si le service n'est pas disponible
     */
    @Observed(name = "http.client.event.getInfo", contextualName = "get-event-info")
    public EventInfoDTO getEventInfo(Long eventId) {
        try {
            String url = eventServiceUrl + "/api/events/" + eventId;
            log.debug("Appel au service event: {}", url);

            ResponseEntity<EventInfoDTO> response = restTemplate.getForEntity(url, EventInfoDTO.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.debug("Événement trouvé: {}", response.getBody().getTitle());
                return response.getBody();
            }

            throw new EventServiceUnavailableException("Événement non trouvé: " + eventId);
        } catch (RestClientException ex) {
            log.error("Erreur lors de l'appel au service event: {}", ex.getMessage());
            throw new EventServiceUnavailableException(
                    "Service événements indisponible: " + ex.getMessage(), ex);
        }
    }

    /**
     * Vérifie la disponibilité des places pour un événement.
     *
     * @param eventId        ID de l'événement
     * @param requestedSeats Nombre de places demandées
     * @return true si les places sont disponibles
     */
    @Observed(name = "http.client.event.checkAvailability", contextualName = "check-event-availability")
    public boolean checkAvailability(Long eventId, int requestedSeats) {
        try {
            EventInfoDTO event = getEventInfo(eventId);
            return event.getAvailableSeats() != null && event.getAvailableSeats() >= requestedSeats;
        } catch (EventServiceUnavailableException ex) {
            log.warn("Impossible de vérifier la disponibilité: {}", ex.getMessage());
            throw ex;
        }
    }

    /**
     * Réserve des places pour un événement (déduction des places disponibles).
     *
     * @param eventId ID de l'événement
     * @param seats   Nombre de places à réserver
     * @return true si la réservation a réussi
     */
    @Observed(name = "http.client.event.reserveSeats", contextualName = "reserve-event-seats")
    public boolean reserveSeats(Long eventId, int seats) {
        try {
            String url = eventServiceUrl + "/api/events/" + eventId + "/reserve?seats=" + seats;
            log.info("Réservation de {} places pour l'événement {}", seats, eventId);

            ResponseEntity<Void> response = restTemplate.postForEntity(url, null, Void.class);

            boolean success = response.getStatusCode().is2xxSuccessful();
            if (success) {
                log.info("Places réservées avec succès pour l'événement {}", eventId);
            }
            return success;
        } catch (RestClientException ex) {
            log.error("Erreur lors de la réservation des places: {}", ex.getMessage());
            throw new EventServiceUnavailableException(
                    "Impossible de réserver les places: " + ex.getMessage(), ex);
        }
    }

    /**
     * Libère des places pour un événement (annulation/expiration).
     *
     * @param eventId ID de l'événement
     * @param seats   Nombre de places à libérer
     * @return true si la libération a réussi
     */
    @Observed(name = "http.client.event.releaseSeats", contextualName = "release-event-seats")
    public boolean releaseSeats(Long eventId, int seats) {
        try {
            String url = eventServiceUrl + "/api/events/" + eventId + "/release?seats=" + seats;
            log.info("Libération de {} places pour l'événement {}", seats, eventId);

            ResponseEntity<Void> response = restTemplate.postForEntity(url, null, Void.class);

            boolean success = response.getStatusCode().is2xxSuccessful();
            if (success) {
                log.info("Places libérées avec succès pour l'événement {}", eventId);
            }
            return success;
        } catch (RestClientException ex) {
            log.error("Erreur lors de la libération des places: {}", ex.getMessage());
            // En cas d'erreur, on log mais on ne bloque pas le processus d'annulation
            return false;
        }
    }
}
