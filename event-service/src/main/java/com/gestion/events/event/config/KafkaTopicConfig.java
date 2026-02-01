package com.gestion.events.event.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic eventCreatedTopic() {
        return TopicBuilder.name("event-created")
                .partitions(1)
                .replicas(1)
                .build();
    }
}
