package com.example.sportsevent.controller;

import com.example.sportsevent.model.EventStatusRequest;
import com.example.sportsevent.service.EventService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

/**
 * REST controller for managing event status.
 */
@Slf4j
@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /**
     * Updates the status of an event (live or not live).
     */
    @PostMapping("/status")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @Valid @RequestBody EventStatusRequest request) {

        log.info("Received status update: eventId={}, status={}",
                request.eventId(), request.status());

        eventService.updateEventStatus(request.eventId(), request.isLive());

        return ResponseEntity.ok(Map.of(
                "eventId", request.eventId(),
                "status", request.isLive() ? "live" : "not_live",
                "message", "Event status updated successfully"));
    }

    /**
     * Returns all currently live events.
     */
    @GetMapping("/live")
    public ResponseEntity<Map<String, Object>> getLiveEvents() {
        Set<String> liveEvents = eventService.getLiveEvents();
        return ResponseEntity.ok(Map.of(
                "count", liveEvents.size(),
                "events", liveEvents));
    }
}
