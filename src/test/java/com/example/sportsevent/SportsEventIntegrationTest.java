package com.example.sportsevent;

import com.example.sportsevent.model.EventScore;
import com.example.sportsevent.model.ScoreMessage;
import com.example.sportsevent.service.ExternalApiService;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EmbeddedKafka(partitions = 1, topics = { "sports-events" })
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "app.scheduler.poll-interval-ms=1000", // Fast polling for test
        "app.kafka.topic=sports-events"
})
class SportsEventIntegrationTest {

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private ExternalApiService externalApiService;

    private Consumer<String, ScoreMessage> consumer;

    @BeforeEach
    void setUp() {
        Map<String, Object> consumerProps = KafkaTestUtils.consumerProps("testGroup", "true", embeddedKafkaBroker);
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        consumerProps.put(JsonDeserializer.TRUSTED_PACKAGES, "*");

        DefaultKafkaConsumerFactory<String, ScoreMessage> cf = new DefaultKafkaConsumerFactory<>(
                consumerProps,
                new StringDeserializer(),
                new JsonDeserializer<>(ScoreMessage.class));

        consumer = cf.createConsumer();
        consumer.subscribe(Collections.singleton("sports-events"));
    }

    @AfterEach
    void tearDown() {
        if (consumer != null) {
            consumer.close();
        }
    }

    @Test
    @DisplayName("End-to-end integration: Mark event live -> Scheduler polls -> Kafka message published")
    void testEndToEndFlow() {
        String eventId = "integration-event-1";

        // Mock external service response
        when(externalApiService.fetchScore(eventId))
                .thenReturn(new EventScore(eventId, "2:1"));

        // 1. Mark event as live via API
        Map<String, Object> request = Map.of("eventId", eventId, "status", "live");
        restTemplate.postForEntity("/events/status", request, Map.class);

        // 2. Wait for message on Kafka topic
        // As scheduler runs every 1s, we might get multiple records. We just need to
        // verify at least one.
        ConsumerRecords<String, ScoreMessage> records = KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(5));

        assertThat(records.count()).isGreaterThanOrEqualTo(1);

        ScoreMessage record = records.iterator().next().value();
        assertThat(record.eventId()).isEqualTo(eventId);
        assertThat(record.currentScore()).isEqualTo("2:1");
        assertThat(record.source()).isNotNull();
    }
}
