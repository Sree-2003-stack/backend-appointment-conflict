package com.healthcare.appointments.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

public record StateResponse(@JsonProperty("state_version") long stateVersion,
                            @JsonProperty("created_at") Instant createdAt,
                            List<AppointmentView> appointments) {
    public record AppointmentView(@JsonProperty("event_id") String eventId,
                                  @JsonProperty("doctor_id") String doctorId,
                                  @JsonProperty("room_id") String roomId,
                                  @JsonProperty("start_time") Instant startTime,
                                  @JsonProperty("end_time") Instant endTime,
                                  @JsonProperty("patient_id") String patientId,
                                  String source) {}
}
