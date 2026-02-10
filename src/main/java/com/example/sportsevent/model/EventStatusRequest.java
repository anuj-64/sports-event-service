package com.example.sportsevent.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload for updating event status.
 */
public record EventStatusRequest(
        @NotBlank(message = "eventId is required") String eventId,

        @NotNull(message = "status is required") @Pattern(regexp = "^(live|not_live|not-live|not live)$", flags = Pattern.Flag.CASE_INSENSITIVE, message = "status must be 'live' or 'not_live'") String status) {
    public boolean isLive() {
        return "live".equalsIgnoreCase(status);
    }
}
