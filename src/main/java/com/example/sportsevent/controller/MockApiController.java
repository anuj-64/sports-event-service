package com.example.sportsevent.controller;

import com.example.sportsevent.model.EventScore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Mock external API for testing purposes.
 * Simulates an external score service.
 * 
 * Enabled via app.mock-api.enabled=true in application.yml
 */
@Slf4j
@RestController
@RequestMapping("/mock")
@ConditionalOnProperty(name = "app.mock-api.enabled", havingValue = "true")
public class MockApiController {

    /**
     * Returns a mock score for the given event.
     * Simulates varying scores for realism.
     */
    @GetMapping("/score")
    public EventScore getScore(@RequestParam String eventId) {
        // Generate random score for demonstration
        int homeScore = ThreadLocalRandom.current().nextInt(5);
        int awayScore = ThreadLocalRandom.current().nextInt(5);
        String score = homeScore + ":" + awayScore;

        log.debug("Mock API returning score {} for event {}", score, eventId);

        return new EventScore(eventId, score);
    }
}
