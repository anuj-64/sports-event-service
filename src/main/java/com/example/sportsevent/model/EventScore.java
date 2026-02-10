package com.example.sportsevent.model;

/**
 * Response from external score API.
 */
public record EventScore(
                String eventId,
                String currentScore) {
}
