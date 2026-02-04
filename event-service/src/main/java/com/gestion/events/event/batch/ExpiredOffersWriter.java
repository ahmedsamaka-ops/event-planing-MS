package com.gestion.events.event.batch;

import com.gestion.events.event.model.Offer;
import com.gestion.events.event.repository.OfferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ExpiredOffersWriter implements ItemWriter<Offer> {

    private final OfferRepository offerRepository;

    @Override
    public void write(Chunk<? extends Offer> chunk) throws Exception {
        log.info("Deleting {} expired offers", chunk.size());
        offerRepository.deleteAll(chunk.getItems());
    }
}
