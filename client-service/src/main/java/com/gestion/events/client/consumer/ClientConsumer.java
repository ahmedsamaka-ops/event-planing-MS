package com.gestion.events.client.consumer;

import com.gestion.events.client.dto.UserRegisteredEvent;
import com.gestion.events.client.service.ClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClientConsumer {

    private final ClientService clientService;

    @KafkaListener(topics = "user.registration", groupId = "client-service-group")
    public void consumeUserRegisteredEvent(UserRegisteredEvent event) {
        log.info("Received UserRegisteredEvent: {}", event.getUsername());
        try {
            clientService.createClientFromUser(event);
        } catch (Exception e) {
            log.error("Error processing UserRegisteredEvent: {}", e.getMessage(), e);
            // We might want to send to a DLQ here ideally
        }
    }
}
