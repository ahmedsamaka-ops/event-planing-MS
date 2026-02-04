package com.gestion.events.event.batch;

import com.gestion.events.event.model.Offer;
import com.gestion.events.event.repository.OfferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class ExpiredOffersReader implements ItemReader<Offer> {

    private final OfferRepository offerRepository;
    private Iterator<Offer> offerIterator;

    @Override
    public Offer read() {
        if (offerIterator == null) {
            List<Offer> expiredOffers = offerRepository.findByDateExpirationBefore(LocalDateTime.now());
            if (expiredOffers.isEmpty()) {
                return null;
            }
            log.info("Found {} expired offers", expiredOffers.size());
            offerIterator = expiredOffers.iterator();
        }

        if (offerIterator != null && offerIterator.hasNext()) {
            return offerIterator.next();
        } else {
            offerIterator = null; // Reset for next job execution if reader is reused (scoped step)
            return null;
        }
    }
}
