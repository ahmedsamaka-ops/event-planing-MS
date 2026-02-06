package com.gestion.events.event.health;

import com.gestion.events.event.client.ReservationClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ReservationServiceHealthIndicator implements HealthIndicator {

    private final ReservationClient reservationClient;

    @Override
    public Health health() {
        try {
            // Attempt to call a lightweight endpoint on the reservation service
            // We'll assume if the client can be used, the service is up
            // Since we don't have a specific health endpoint, we check connectivity
            reservationClient.getConfirmedReservationsCount(1L);
            
            return Health.up()
                    .withDetail("service", "reservation-service")
                    .withDetail("status", "Reachable via Feign")
                    .build();
        } catch (FeignException.NotFound e) {
            // 404 means the service is up, just the resource doesn't exist (which is expected)
            return Health.up()
                    .withDetail("service", "reservation-service")
                    .withDetail("status", "Reachable (404 is expected)")
                    .build();
        } catch (FeignException e) {
            log.error("Reservation service health check failed", e);
            return Health.down()
                    .withDetail("service", "reservation-service")
                    .withDetail("error", "HTTP " + e.status() + ": " + e.getMessage())
                    .build();
        } catch (Exception e) {
            log.error("Reservation service health check failed", e);
            return Health.down()
                    .withDetail("service", "reservation-service")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
