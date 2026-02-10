package com.example.sportsevent.model;

import java.time.Instant;

/**
 * Message payload published to Kafka.
 */
public record ScoreMessage(
        String eventId,
        String currentScore,
        Instant timestamp,
        String source) {
    public static ScoreMessage from(EventScore score, String source) {
        return new ScoreMessage(
                score.eventId(),
                score.currentScore(),
                Instant.now(),
                source);
    }
}
