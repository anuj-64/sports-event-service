package com.example.sportsevent.controller;

import com.example.sportsevent.service.EventService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for EventController.
 */
@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventService eventService;

    @Test
    @DisplayName("POST /events/status with valid live status should update event")
    void updateStatus_ValidLiveRequest_ShouldReturnOk() throws Exception {
        String requestBody = """
                {
                    "eventId": "event-123",
                    "status": "live"
                }
                """;

        mockMvc.perform(post("/events/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value("event-123"))
                .andExpect(jsonPath("$.status").value("live"))
                .andExpect(jsonPath("$.message").value("Event status updated successfully"));

        verify(eventService).updateEventStatus("event-123", true);
    }

    @Test
    @DisplayName("POST /events/status with not_live status should update event")
    void updateStatus_NotLiveRequest_ShouldReturnOk() throws Exception {
        String requestBody = """
                {
                    "eventId": "event-456",
                    "status": "not_live"
                }
                """;

        mockMvc.perform(post("/events/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value("event-456"))
                .andExpect(jsonPath("$.status").value("not_live"));

        verify(eventService).updateEventStatus("event-456", false);
    }

    @Test
    @DisplayName("POST /events/status with missing eventId should return 400")
    void updateStatus_MissingEventId_ShouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "status": "live"
                }
                """;

        mockMvc.perform(post("/events/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(eventService, never()).updateEventStatus(any(), anyBoolean());
    }

    @Test
    @DisplayName("POST /events/status with invalid status should return 400")
    void updateStatus_InvalidStatus_ShouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "eventId": "event-123",
                    "status": "invalid"
                }
                """;

        mockMvc.perform(post("/events/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(eventService, never()).updateEventStatus(any(), anyBoolean());
    }

    @Test
    @DisplayName("GET /events/live should return all live events")
    void getLiveEvents_ShouldReturnLiveEvents() throws Exception {
        when(eventService.getLiveEvents()).thenReturn(Set.of("event-1", "event-2"));

        mockMvc.perform(get("/events/live"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.events").isArray());
    }
}
