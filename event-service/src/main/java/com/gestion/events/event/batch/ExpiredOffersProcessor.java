package com.gestion.events.event.batch;

import com.gestion.events.event.dto.OfferExpiredEvent;
import com.gestion.events.event.model.Offer;
import com.gestion.events.event.producer.EventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ExpiredOffersProcessor implements ItemProcessor<Offer, Offer> {

    private final EventProducer eventProducer;

    @Override
    public Offer process(Offer offer) throws Exception {
        log.info("Processing expired offer id: {}", offer.getId());
        
        // Notify manager via Kafka
        OfferExpiredEvent event = new OfferExpiredEvent(
                offer.getId(),
                offer.getIdEvent(),
                offer.getPrixPromo(),
                offer.getDateExpiration()
        );
        eventProducer.sendOfferExpired(event);

        return offer;
    }
}
