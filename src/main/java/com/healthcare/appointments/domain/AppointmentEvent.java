package com.healthcare.appointments.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "appointment_events", indexes = {
        @Index(name = "idx_event_order", columnList = "start_time,event_id"),
        @Index(name = "idx_event_doctor", columnList = "doctor_id,start_time"),
        @Index(name = "idx_event_room", columnList = "room_id,start_time")})
public class AppointmentEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "event_id", nullable = false, unique = true, updatable = false, length = 120) private String eventId;
    @Column(name = "doctor_id", nullable = false, length = 120) private String doctorId;
    @Column(name = "room_id", nullable = false, length = 120) private String roomId;
    @Column(name = "start_time", nullable = false) private Instant startTime;
    @Column(name = "end_time", nullable = false) private Instant endTime;
    @Column(name = "patient_id", nullable = false, length = 120) private String patientId;
    @Column(nullable = false, length = 120) private String source;
    @Column(name = "received_at", nullable = false, updatable = false) private Instant receivedAt;
    @Column(nullable = false) private boolean accepted;
    protected AppointmentEvent() {}
    public AppointmentEvent(String eventId, String doctorId, String roomId, Instant startTime, Instant endTime, String patientId, String source) {
        this.eventId = eventId; this.doctorId = doctorId; this.roomId = roomId; this.startTime = startTime; this.endTime = endTime;
        this.patientId = patientId; this.source = source; this.receivedAt = Instant.now();
    }
    public String getEventId() { return eventId; } public String getDoctorId() { return doctorId; } public String getRoomId() { return roomId; }
    public Instant getStartTime() { return startTime; } public Instant getEndTime() { return endTime; } public String getPatientId() { return patientId; }
    public String getSource() { return source; } public Instant getReceivedAt() { return receivedAt; } public boolean isAccepted() { return accepted; }
    public void setAccepted(boolean accepted) { this.accepted = accepted; }
}
