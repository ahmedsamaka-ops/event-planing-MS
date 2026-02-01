package com.gestion.events.event.controller;

import com.gestion.events.event.dto.EventCreatedEvent;
import com.gestion.events.event.producer.EventProducer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test/events")
public class TestEventController {

    private final EventProducer eventProducer;

    public TestEventController(EventProducer eventProducer) {
        this.eventProducer = eventProducer;
    }

    @PostMapping("/publish")
    public String publishEvent(@RequestBody EventCreatedEvent event) {
        eventProducer.sendEventCreated(event);
        return "Event published";
    }
}
