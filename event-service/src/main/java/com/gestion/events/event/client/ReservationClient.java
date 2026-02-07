package com.gestion.events.event.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.util.Map;

@FeignClient(name = "reservation-service", url = "${application.config.reservation-url:}")
// Providing a default empty URL allows it to use Service Discovery (Eureka) if
// strictly needed,
// or I can configure a manual url in properties for testing.
public interface ReservationClient {

    @GetMapping("/api/reservations/count/event/{eventId}")
    Long getConfirmedReservationsCount(@PathVariable("eventId") Long eventId);

    @GetMapping("/api/reservations/stats/event/{eventId}")
    Map<LocalDate, Long> getReservationStats(@PathVariable("eventId") Long eventId);
}
