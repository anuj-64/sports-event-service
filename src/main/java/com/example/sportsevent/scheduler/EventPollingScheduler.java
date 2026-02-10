package com.example.sportsevent.scheduler;

import com.example.sportsevent.model.EventScore;
import com.example.sportsevent.model.ScoreMessage;
import com.example.sportsevent.service.EventService;
import com.example.sportsevent.service.ExternalApiService;
import com.example.sportsevent.service.KafkaPublisherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Scheduler that polls external API for live events every 10 seconds.
 */
@Slf4j
@Component
public class EventPollingScheduler {

    private final EventService eventService;
    private final ExternalApiService externalApiService;
    private final KafkaPublisherService kafkaPublisherService;
    private final String appName;

    public EventPollingScheduler(
            EventService eventService,
            ExternalApiService externalApiService,
            KafkaPublisherService kafkaPublisherService,
            @Value("${spring.application.name}") String appName) {
        this.eventService = eventService;
        this.externalApiService = externalApiService;
        this.kafkaPublisherService = kafkaPublisherService;
        this.appName = appName;
    }

    /**
     * Polls external API for all live events and publishes scores to Kafka.
     * Runs every 10 seconds as per requirements.
     */
    @Scheduled(fixedRateString = "${app.scheduler.poll-interval-ms:10000}")
    public void pollLiveEvents() {
        Set<String> liveEvents = Set.copyOf(eventService.getLiveEvents());

        if (liveEvents.isEmpty()) {
            log.debug("No live events to poll");
            return;
        }

        log.info("Polling {} live event(s)", liveEvents.size());

        for (String eventId : liveEvents) {
            try {
                processEvent(eventId);
            } catch (Exception e) {
                log.error("Error processing event {}: {}", eventId, e.getMessage(), e);
            }
        }
    }

    /**
     * Processes a single event: fetches score and publishes to Kafka.
     */
    private void processEvent(String eventId) {
        log.debug("Processing event: {}", eventId);

        // Fetch score from external API
        EventScore score = externalApiService.fetchScore(eventId);

        if (score == null) {
            log.warn("Could not fetch score for event {}, skipping", eventId);
            return;
        }

        // Transform to message and publish
        ScoreMessage message = ScoreMessage.from(score, appName);
        kafkaPublisherService.publishScore(message);
    }
}
