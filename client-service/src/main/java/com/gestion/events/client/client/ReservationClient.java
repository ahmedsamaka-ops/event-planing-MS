package com.gestion.events.client.client;

import com.gestion.events.client.dto.ReservationHistoryDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(name = "reservation-service")
public interface ReservationClient {

    @GetMapping("/api/reservations/user/{userId}")
    @CircuitBreaker(name = "reservation-service", fallbackMethod = "getReservationsFallback")
    Page<ReservationHistoryDTO> getReservationsByUser(
            @PathVariable("userId") UUID userId,
            @RequestParam(required = false) String status,
            Pageable pageable);

    default Page<ReservationHistoryDTO> getReservationsFallback(UUID userId, String status, Pageable pageable,
            Throwable t) {
        // Return empty page or cached data in case of failure
        return Page.empty(pageable);
    }
}
