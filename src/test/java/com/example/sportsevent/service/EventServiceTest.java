package com.example.sportsevent.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for EventService.
 */
class EventServiceTest {

    private EventService eventService;

    @BeforeEach
    void setUp() {
        eventService = new EventService();
    }

    @Test
    @DisplayName("Should add event to live events when status is live")
    void updateEventStatus_WhenLive_ShouldAddToLiveEvents() {
        // When
        eventService.updateEventStatus("event-123", true);

        // Then
        assertThat(eventService.getLiveEvents()).contains("event-123");
        assertThat(eventService.isEventLive("event-123")).isTrue();
    }

    @Test
    @DisplayName("Should remove event from live events when status is not live")
    void updateEventStatus_WhenNotLive_ShouldRemoveFromLiveEvents() {
        // Given
        eventService.updateEventStatus("event-123", true);

        // When
        eventService.updateEventStatus("event-123", false);

        // Then
        assertThat(eventService.getLiveEvents()).doesNotContain("event-123");
        assertThat(eventService.isEventLive("event-123")).isFalse();
    }

    @Test
    @DisplayName("Should handle multiple live events")
    void updateEventStatus_MultipleEvents_ShouldTrackAll() {
        // When
        eventService.updateEventStatus("event-1", true);
        eventService.updateEventStatus("event-2", true);
        eventService.updateEventStatus("event-3", true);

        // Then
        Set<String> liveEvents = eventService.getLiveEvents();
        assertThat(liveEvents).hasSize(3);
        assertThat(liveEvents).containsExactlyInAnyOrder("event-1", "event-2", "event-3");
    }

    @Test
    @DisplayName("Should return correct count of live events")
    void getLiveEventCount_ShouldReturnCorrectCount() {
        // When
        eventService.updateEventStatus("event-1", true);
        eventService.updateEventStatus("event-2", true);

        // Then
        assertThat(eventService.getLiveEventCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should handle duplicate live updates gracefully")
    void updateEventStatus_DuplicateLive_ShouldNotDuplicate() {
        // When
        eventService.updateEventStatus("event-123", true);
        eventService.updateEventStatus("event-123", true);

        // Then
        assertThat(eventService.getLiveEventCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should handle removing non-existent event gracefully")
    void updateEventStatus_RemoveNonExistent_ShouldNotThrow() {
        // When/Then - should not throw
        eventService.updateEventStatus("non-existent", false);
        assertThat(eventService.getLiveEventCount()).isZero();
    }
}
