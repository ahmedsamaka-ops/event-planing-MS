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
        kafkaTemplate.send("reservations.lifecycle", event.getReservationId().toString(), event);
    }

    public void sendReservationCreated(com.gestion.events.reservation.dto.ReservationCreatedEvent event) {
        LOGGER.info(String.format("Producing reservation created -> %s", event));
        kafkaTemplate.send("reservations.lifecycle", event.getReservationId().toString(), event);
    }

    public void sendReservationCancelled(com.gestion.events.reservation.dto.ReservationCancelledEvent event) {
        LOGGER.info(String.format("Producing reservation cancelled -> %s", event));
        kafkaTemplate.send("reservations.lifecycle", event.getReservationId().toString(), event);
    }

    public void sendReservationExpired(com.gestion.events.reservation.dto.ReservationExpiredEvent event) {
        LOGGER.info(String.format("Producing reservation expired -> %s", event));
        kafkaTemplate.send("reservations.lifecycle", event.getReservationId().toString(), event);
    }

    public void sendReservationModified(com.gestion.events.reservation.dto.ReservationModifiedEvent event) {
        LOGGER.info(String.format("Producing reservation modified -> %s", event));
        kafkaTemplate.send("reservations.lifecycle", event.getReservationId().toString(), event);
    }
}
