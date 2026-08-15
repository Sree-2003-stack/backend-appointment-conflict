package com.healthcare.appointments.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record BookingEventRequest(
        @JsonProperty("event_id") @NotBlank String eventId,
        @JsonProperty("doctor_id") @NotBlank String doctorId,
        @JsonProperty("room_id") @NotBlank String roomId,
        @JsonProperty("start_time") @NotNull Instant startTime,
        @JsonProperty("end_time") @NotNull Instant endTime,
        @JsonProperty("patient_id") @NotBlank String patientId,
        @NotBlank String source) {}
