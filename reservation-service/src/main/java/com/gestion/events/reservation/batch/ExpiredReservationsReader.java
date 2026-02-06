package com.gestion.events.reservation.batch;

import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

/**
 * Reader Spring Batch pour lire les réservations PENDING expirées (> 24h).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ExpiredReservationsReader implements ItemReader<Reservation> {

    private final ReservationRepository reservationRepository;
    
    private Iterator<Reservation> reservationIterator;
    private boolean initialized = false;

    @Override
    public Reservation read() {
        if (!initialized) {
            initialize();
        }
        
        if (reservationIterator != null && reservationIterator.hasNext()) {
            Reservation reservation = reservationIterator.next();
            log.debug("📖 Lecture réservation expirée: {}", reservation.getId());
            return reservation;
        }
        
        // Reset pour la prochaine exécution
        initialized = false;
        return null;
    }

    /**
     * Initialise le reader en chargeant les réservations expirées.
     */
    private void initialize() {
        LocalDateTime expirationTime = LocalDateTime.now().minusHours(24);
        
        log.info("🔍 Recherche des réservations PENDING créées avant {}", expirationTime);
        
        List<Reservation> expiredReservations = reservationRepository
                .findPendingReservationsCreatedBefore(ReservationStatus.PENDING, expirationTime);
        
        log.info("📋 {} réservations expirées trouvées", expiredReservations.size());
        
        this.reservationIterator = expiredReservations.iterator();
        this.initialized = true;
    }

    /**
     * Reset le reader pour une nouvelle exécution.
     */
    public void reset() {
        this.initialized = false;
        this.reservationIterator = null;
    }
}
