package com.gestion.events.event.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class EventMetrics {

    private final Counter eventsCreatedCounter;
    private final Counter eventsDeletedCounter;
    private final Counter offersCreatedCounter;
    private final Counter eventViewsCounter;
    private final Timer eventSearchTimer;

    public EventMetrics(MeterRegistry registry) {
        this.eventsCreatedCounter = Counter.builder("events.created")
                .description("Total number of events created")
                .register(registry);

        this.eventsDeletedCounter = Counter.builder("events.deleted")
                .description("Total number of events deleted")
                .register(registry);

        this.offersCreatedCounter = Counter.builder("offers.created")
                .description("Total number of promotional offers created")
                .register(registry);

        this.eventViewsCounter = Counter.builder("events.views")
                .description("Total number of event views")
                .register(registry);

        this.eventSearchTimer = Timer.builder("event.search.duration")
                .description("Time taken to search events")
                .register(registry);
    }

    public void incrementEventsCreated() {
        eventsCreatedCounter.increment();
    }

    public void incrementEventsDeleted() {
        eventsDeletedCounter.increment();
    }

    public void incrementOffersCreated() {
        offersCreatedCounter.increment();
    }

    public void incrementEventViews() {
        eventViewsCounter.increment();
    }

    public Timer getEventSearchTimer() {
        return eventSearchTimer;
    }
}
