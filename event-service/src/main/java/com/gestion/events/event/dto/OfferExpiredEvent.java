package com.gestion.events.event.dto;

import java.time.LocalDateTime;

public record OfferExpiredEvent(
    Long offerId,
    Long eventId,
    Double prixPromo,
    LocalDateTime dateExpiration
) {}
