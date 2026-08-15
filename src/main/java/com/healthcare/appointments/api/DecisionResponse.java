package com.healthcare.appointments.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record DecisionResponse(String decision, boolean replay,
        @JsonProperty("state_version") long stateVersion,
        @JsonProperty("conflicting_event_ids") List<String> conflictingEventIds,
        String message) {}
