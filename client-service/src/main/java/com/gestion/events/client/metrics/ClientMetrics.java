package com.gestion.events.client.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ClientMetrics {

    private final Counter clientsRegisteredCounter;
    private final Counter clientsUpdatedCounter;
    private final Counter clientsDeletedCounter;
    private final Timer clientSearchTimer;
    private final AtomicInteger totalClients;

    public ClientMetrics(MeterRegistry registry) {
        this.clientsRegisteredCounter = Counter.builder("clients.registered")
                .description("Total number of clients registered")
                .tag("type", "business")
                .register(registry);

        this.clientsUpdatedCounter = Counter.builder("clients.updated")
                .description("Total number of clients updated")
                .tag("type", "business")
                .register(registry);

        this.clientsDeletedCounter = Counter.builder("clients.deleted")
                .description("Total number of clients deleted")
                .tag("type", "business")
                .register(registry);

        this.clientSearchTimer = Timer.builder("client.search.duration")
                .description("Time taken to search clients")
                .tag("type", "business")
                .register(registry);

        this.totalClients = new AtomicInteger(0);
        Gauge.builder("clients.total", totalClients, AtomicInteger::get)
                .description("Total number of clients in the system")
                .tag("type", "business")
                .register(registry);
    }

    public void incrementClientsRegistered() {
        clientsRegisteredCounter.increment();
        totalClients.incrementAndGet();
    }

    public void incrementClientsUpdated() {
        clientsUpdatedCounter.increment();
    }

    public void incrementClientsDeleted() {
        clientsDeletedCounter.increment();
        totalClients.decrementAndGet();
    }

    public Timer getClientSearchTimer() {
        return clientSearchTimer;
    }

    public void setTotalClients(int count) {
        totalClients.set(count);
    }
}
