package com.gestion.events.reservation.controller;

import com.gestion.events.reservation.dto.ReservationConfirmedEvent;
import com.gestion.events.reservation.producer.ReservationProducer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test/reservations")
public class TestReservationController {

    private final ReservationProducer reservationProducer;

    public TestReservationController(ReservationProducer reservationProducer) {
        this.reservationProducer = reservationProducer;
    }

    @PostMapping("/confirm")
    public String confirmReservation(@RequestBody ReservationConfirmedEvent event) {
        reservationProducer.sendReservationConfirmed(event);
        return "Reservation confirmed";
    }
}
