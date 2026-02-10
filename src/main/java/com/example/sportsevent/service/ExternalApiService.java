package com.example.sportsevent.service;

import com.example.sportsevent.model.EventScore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Service for calling external score API.
 * Uses an injected RestTemplate (configured with timeouts in
 * RestTemplateConfig).
 */
@Slf4j
@Service
public class ExternalApiService {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public ExternalApiService(
            RestTemplate restTemplate,
            @Value("${app.external-api.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    /**
     * Fetches the current score for an event from the external API.
     *
     * @param eventId The event to fetch score for
     * @return EventScore or null if the call fails
     */
    public EventScore fetchScore(String eventId) {
        String url = baseUrl + "?eventId=" + eventId;

        try {
            log.debug("Calling external API for event {}: {}", eventId, url);

            ResponseEntity<EventScore> response = restTemplate.getForEntity(url, EventScore.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.debug("Received score for event {}: {}", eventId, response.getBody().currentScore());
                return response.getBody();
            } else {
                log.warn("Unexpected response for event {}: status={}", eventId, response.getStatusCode());
                return null;
            }
        } catch (RestClientException e) {
            log.error("Failed to fetch score for event {}: {}", eventId, e.getMessage());
            return null;
        }
    }
}
