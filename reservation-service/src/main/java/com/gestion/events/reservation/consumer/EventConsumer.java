package com.gestion.events.reservation.consumer;

import com.gestion.events.reservation.dto.EventCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class EventConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventConsumer.class);

    @KafkaListener(topics = "event-created", groupId = "reservation-service-group")
    public void consume(EventCreatedEvent event) {
        LOGGER.info(String.format("Consumed event -> %s", event));
        // Logic to handle event (e.g. save to local DB or update cache)
    }
}
