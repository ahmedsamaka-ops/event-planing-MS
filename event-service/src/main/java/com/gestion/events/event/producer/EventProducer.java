package com.gestion.events.event.producer;

import com.gestion.events.event.dto.EventCreatedEvent;
import com.gestion.events.event.dto.OfferExpiredEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EventProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventProducer.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public EventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEventCreated(EventCreatedEvent event) {
        LOGGER.info(String.format("Producing event -> %s", event));
        kafkaTemplate.send("event-created", event);
    }

    public void sendOfferExpired(OfferExpiredEvent event) {
        LOGGER.info(String.format("Producing expired offer notification -> %s", event));
        kafkaTemplate.send("offer-expired", event);
    }
}
