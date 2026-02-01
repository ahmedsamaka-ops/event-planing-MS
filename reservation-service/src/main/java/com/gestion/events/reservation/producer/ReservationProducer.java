package com.gestion.events.reservation.producer;

import com.gestion.events.reservation.dto.ReservationConfirmedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ReservationProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReservationProducer.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ReservationProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendReservationConfirmed(ReservationConfirmedEvent event) {
        LOGGER.info(String.format("Producing reservation confirmed -> %s", event));
        kafkaTemplate.send("reservation-confirmed", event);
    }
}
