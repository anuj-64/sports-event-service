package com.example.sportsevent.config;

import com.example.sportsevent.model.ScoreMessage;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

/**
 * Kafka configuration for the application.
 */
@Configuration
public class KafkaConfig {

    @Value("${app.kafka.topic}")
    private String topicName;

    /**
     * Creates the sports-events topic if it doesn't exist.
     */
    @Bean
    public NewTopic sportEventsTopic() {
        return TopicBuilder.name(topicName)
                .partitions(3)
                .replicas(1)
                .build();
    }

    /**
     * Configures KafkaTemplate for ScoreMessage.
     */
    @Bean
    public KafkaTemplate<String, ScoreMessage> kafkaTemplate(
            ProducerFactory<String, ScoreMessage> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
