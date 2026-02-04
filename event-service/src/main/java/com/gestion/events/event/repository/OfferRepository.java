package com.gestion.events.event.repository;

import com.gestion.events.event.model.Offer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {
    List<Offer> findByEventId(Long eventId); // Alias for convenience if needed, or remove if unused
    List<Offer> findByIdEvent(Long idEvent);
    List<Offer> findByDateExpirationBefore(LocalDateTime date);
}
