package com.healthcare.appointments.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "state_snapshots")
public class StateSnapshot {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long version;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Lob @Column(name = "appointments_json", nullable = false, columnDefinition = "LONGTEXT") private String appointmentsJson;
    protected StateSnapshot() {}
    public StateSnapshot(String appointmentsJson) { this.createdAt = Instant.now(); this.appointmentsJson = appointmentsJson; }
    public Long getVersion() { return version; } public Instant getCreatedAt() { return createdAt; } public String getAppointmentsJson() { return appointmentsJson; }
}
