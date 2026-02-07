package com.gestion.events.event.dto;

import java.time.LocalDateTime;

public record OfferPublishedEvent(
        Long offerId,
        Long eventId,
        Double prixPromo,
        Integer pourcentageReduction,
        LocalDateTime dateExpiration,
        LocalDateTime timestamp) {
}
