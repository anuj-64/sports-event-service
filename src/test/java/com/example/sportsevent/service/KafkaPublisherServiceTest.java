package com.example.sportsevent.service;

import com.example.sportsevent.model.ScoreMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for KafkaPublisherService.
 */
@ExtendWith(MockitoExtension.class)
class KafkaPublisherServiceTest {

    @Mock
    private KafkaTemplate<String, ScoreMessage> kafkaTemplate;

    @Test
    @DisplayName("Should publish score message to Kafka topic")
    void publishScore_ValidMessage_ShouldSendToKafka() {
        String topic = "sports-events";
        KafkaPublisherService service = new KafkaPublisherService(kafkaTemplate, topic);

        ScoreMessage message = new ScoreMessage("event-123", "2:1", Instant.now(), "test");
        CompletableFuture<SendResult<String, ScoreMessage>> future = new CompletableFuture<>();
        SendResult<String, ScoreMessage> sendResult = mock(SendResult.class);
        when(sendResult.getRecordMetadata()).thenReturn(mock(org.apache.kafka.clients.producer.RecordMetadata.class));
        future.complete(sendResult);

        when(kafkaTemplate.send(eq(topic), eq("event-123"), any(ScoreMessage.class)))
                .thenReturn(future);

        service.publishScore(message);

        verify(kafkaTemplate).send(eq(topic), eq("event-123"), eq(message));
    }

    @Test
    @DisplayName("Should use eventId as Kafka key")
    void publishScore_ShouldUseEventIdAsKey() {
        String topic = "sports-events";
        KafkaPublisherService service = new KafkaPublisherService(kafkaTemplate, topic);

        ScoreMessage message = new ScoreMessage("my-event-id", "0:0", Instant.now(), "test");
        CompletableFuture<SendResult<String, ScoreMessage>> future = new CompletableFuture<>();
        SendResult<String, ScoreMessage> sendResult = mock(SendResult.class);
        when(sendResult.getRecordMetadata()).thenReturn(mock(org.apache.kafka.clients.producer.RecordMetadata.class));
        future.complete(sendResult);

        when(kafkaTemplate.send(anyString(), anyString(), any(ScoreMessage.class)))
                .thenReturn(future);

        service.publishScore(message);

        verify(kafkaTemplate).send(anyString(), eq("my-event-id"), any());
    }
}
