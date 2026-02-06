package com.gestion.events.reservation.batch;

import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

/**
 * Processor Spring Batch pour traiter les réservations expirées.
 * Change le statut de PENDING à EXPIRED.
 */
@Component
@Slf4j
public class ExpiredReservationsProcessor implements ItemProcessor<Reservation, Reservation> {

    @Override
    public Reservation process(Reservation reservation) throws Exception {
        log.info("⚙️ Traitement réservation expirée: {} (créée le {})", 
                reservation.getId(), 
                reservation.getCreatedAt());
        
        // Vérifier que la réservation est toujours en statut PENDING
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            log.warn("⚠️ Réservation {} n'est plus PENDING (statut: {}), ignorée", 
                    reservation.getId(), 
                    reservation.getStatus());
            return null; // Ignorer cette réservation
        }
        
        // Changer le statut
        reservation.setStatus(ReservationStatus.EXPIRED);
        
        log.info("✅ Réservation {} marquée comme EXPIRED", reservation.getId());
        
        return reservation;
    }
}
