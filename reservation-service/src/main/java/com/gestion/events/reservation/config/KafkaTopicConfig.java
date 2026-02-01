package com.gestion.events.reservation.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic reservationConfirmedTopic() {
        return TopicBuilder.name("reservation-confirmed")
                .partitions(1)
                .replicas(1)
                .build();
    }
}
