package com.gestion.events.auth.producer;

import com.gestion.events.auth.dto.UserRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import static org.springframework.kafka.support.KafkaHeaders.TOPIC;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthProducer {

    private final KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate;

    public void sendUserRegistered(UserRegisteredEvent event) {
        log.info("Sending UserRegisteredEvent for user: {}", event.getUsername());
        Message<UserRegisteredEvent> message = MessageBuilder
                .withPayload(event)
                .setHeader(TOPIC, "user.registration")
                .build();
        kafkaTemplate.send(message);
    }
}
