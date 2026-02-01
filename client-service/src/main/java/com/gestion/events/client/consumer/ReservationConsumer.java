package com.gestion.events.client.consumer;

import com.gestion.events.client.dto.ReservationConfirmedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ReservationConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReservationConsumer.class);

    @KafkaListener(topics = "reservation-confirmed", groupId = "client-service-group")
    public void consume(ReservationConfirmedEvent event) {
        LOGGER.info(String.format("Consumed reservation confirmed -> %s", event));
        // Logic to notify client
    }
}
