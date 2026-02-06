package com.gestion.events.reservation.batch;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.producer.ReservationEventPublisher;
import com.gestion.events.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

/**
 * Writer Spring Batch pour sauvegarder les réservations expirées et libérer les places.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ExpiredReservationsWriter implements ItemWriter<Reservation> {

    private final ReservationRepository reservationRepository;
    private final EventServiceClient eventServiceClient;
    private final ReservationEventPublisher eventPublisher;

    @Override
    public void write(Chunk<? extends Reservation> chunk) throws Exception {
        log.info("💾 Sauvegarde de {} réservations expirées", chunk.size());
        
        for (Reservation reservation : chunk) {
            try {
                // Sauvegarder la réservation avec le nouveau statut
                reservationRepository.save(reservation);
                
                // Libérer les places dans le service événement
                try {
                    boolean released = eventServiceClient.releaseSeats(
                            reservation.getEventId(), 
                            reservation.getNombrePlaces());
                    
                    if (released) {
                        log.info("🔓 {} places libérées pour l'événement {}", 
                                reservation.getNombrePlaces(), 
                                reservation.getEventId());
                    }
                } catch (Exception ex) {
                    log.warn("⚠️ Impossible de libérer les places pour l'événement {}: {}", 
                            reservation.getEventId(), 
                            ex.getMessage());
                    // On continue quand même, les places seront libérées plus tard
                }
                
                // Publier l'événement d'expiration via Kafka
                eventPublisher.publishReservationExpired(
                        reservation.getId(),
                        reservation.getUserId(),
                        reservation.getEventId(),
                        reservation.getNombrePlaces());
                
                log.info("✅ Réservation {} expirée et notifiée", reservation.getId());
                
            } catch (Exception ex) {
                log.error("❌ Erreur lors du traitement de la réservation {}: {}", 
                        reservation.getId(), 
                        ex.getMessage());
            }
        }
        
        log.info("✅ Traitement terminé pour {} réservations", chunk.size());
    }
}
