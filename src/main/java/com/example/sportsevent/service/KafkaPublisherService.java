package com.example.sportsevent.service;

import com.example.sportsevent.model.ScoreMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

/**
 * Service for publishing score messages to Kafka.
 * Includes retry logic for transient failures.
 */
@Slf4j
@Service
public class KafkaPublisherService {

    private final KafkaTemplate<String, ScoreMessage> kafkaTemplate;
    private final String topic;

    public KafkaPublisherService(
            KafkaTemplate<String, ScoreMessage> kafkaTemplate,
            @Value("${app.kafka.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    /**
     * Publishes a score message to Kafka with retry logic.
     * Retries up to 3 times with exponential backoff on failure.
     *
     * @param message The score message to publish
     */
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void publishScore(ScoreMessage message) {
        log.info("Publishing score for event {} to topic {}", message.eventId(), topic);

        try {
            SendResult<String, ScoreMessage> result = kafkaTemplate.send(topic, message.eventId(), message).get();
            log.info("Successfully published message for event {} to partition {} offset {}",
                    message.eventId(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
        } catch (Exception e) {
            log.error("Failed to publish message for event {}: {}", message.eventId(), e.getMessage());
            // Rethrow so @Retryable mechanism triggers
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new RuntimeException("Failed to publish to Kafka", e);
        }
    }
}
