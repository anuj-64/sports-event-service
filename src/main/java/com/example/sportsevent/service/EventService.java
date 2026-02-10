package com.example.sportsevent.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages in-memory state of live events.
 * Thread-safe implementation using ConcurrentHashMap.
 */
@Slf4j
@Service
public class EventService {

    private final Set<String> liveEvents = ConcurrentHashMap.newKeySet();

    /**
     * Updates the status of an event.
     *
     * @param eventId The event identifier
     * @param isLive  true if event is live, false otherwise
     */
    public void updateEventStatus(String eventId, boolean isLive) {
        if (isLive) {
            boolean added = liveEvents.add(eventId);
            if (added) {
                log.info("Event {} marked as LIVE", eventId);
            } else {
                log.debug("Event {} was already LIVE", eventId);
            }
        } else {
            boolean removed = liveEvents.remove(eventId);
            if (removed) {
                log.info("Event {} marked as NOT LIVE", eventId);
            } else {
                log.debug("Event {} was already NOT LIVE", eventId);
            }
        }
    }

    /**
     * Returns an unmodifiable view of all live events.
     */
    public Set<String> getLiveEvents() {
        return Collections.unmodifiableSet(liveEvents);
    }

    /**
     * Checks if an event is currently live.
     */
    public boolean isEventLive(String eventId) {
        return liveEvents.contains(eventId);
    }

    /**
     * Returns the count of live events.
     */
    public int getLiveEventCount() {
        return liveEvents.size();
    }
}
