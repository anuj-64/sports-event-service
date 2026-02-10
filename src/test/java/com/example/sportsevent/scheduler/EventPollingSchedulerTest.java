package com.example.sportsevent.scheduler;

import com.example.sportsevent.model.EventScore;
import com.example.sportsevent.model.ScoreMessage;
import com.example.sportsevent.service.EventService;
import com.example.sportsevent.service.ExternalApiService;
import com.example.sportsevent.service.KafkaPublisherService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EventPollingScheduler.
 */
@ExtendWith(MockitoExtension.class)
class EventPollingSchedulerTest {

    @Mock
    private EventService eventService;

    @Mock
    private ExternalApiService externalApiService;

    @Mock
    private KafkaPublisherService kafkaPublisherService;

    @InjectMocks
    private EventPollingScheduler scheduler;

    @Test
    @DisplayName("Should poll and publish scores for all live events")
    void pollLiveEvents_WithLiveEvents_ShouldFetchAndPublish() {
        when(eventService.getLiveEvents()).thenReturn(Set.of("event-1", "event-2"));
        when(externalApiService.fetchScore("event-1"))
                .thenReturn(new EventScore("event-1", "2:1"));
        when(externalApiService.fetchScore("event-2"))
                .thenReturn(new EventScore("event-2", "0:0"));

        scheduler.pollLiveEvents();

        verify(externalApiService).fetchScore("event-1");
        verify(externalApiService).fetchScore("event-2");

        ArgumentCaptor<ScoreMessage> messageCaptor = ArgumentCaptor.forClass(ScoreMessage.class);
        verify(kafkaPublisherService, times(2)).publishScore(messageCaptor.capture());

        assertThat(messageCaptor.getAllValues())
                .extracting(ScoreMessage::eventId)
                .containsExactlyInAnyOrder("event-1", "event-2");
    }

    @Test
    @DisplayName("Should not poll when no live events exist")
    void pollLiveEvents_NoLiveEvents_ShouldNotCallExternalApi() {
        when(eventService.getLiveEvents()).thenReturn(Set.of());

        scheduler.pollLiveEvents();

        verify(externalApiService, never()).fetchScore(any());
        verify(kafkaPublisherService, never()).publishScore(any());
    }

    @Test
    @DisplayName("Should skip publishing when external API returns null")
    void pollLiveEvents_ExternalApiReturnsNull_ShouldSkipPublish() {
        when(eventService.getLiveEvents()).thenReturn(Set.of("event-1"));
        when(externalApiService.fetchScore("event-1")).thenReturn(null);

        scheduler.pollLiveEvents();

        verify(externalApiService).fetchScore("event-1");
        verify(kafkaPublisherService, never()).publishScore(any());
    }

    @Test
    @DisplayName("Should continue processing other events when one fails")
    void pollLiveEvents_OneEventFails_ShouldProcessOthers() {
        when(eventService.getLiveEvents()).thenReturn(Set.of("event-1", "event-2"));
        when(externalApiService.fetchScore("event-1"))
                .thenThrow(new RuntimeException("API error"));
        when(externalApiService.fetchScore("event-2"))
                .thenReturn(new EventScore("event-2", "1:0"));

        scheduler.pollLiveEvents();

        verify(kafkaPublisherService).publishScore(argThat(
                msg -> msg.eventId().equals("event-2")));
    }
}
