package com.healthcare.appointments.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_records", indexes = @Index(name = "idx_audit_event", columnList = "event_id"))
public class AuditRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "event_id", nullable = false, length = 120) private String eventId;
    @Lob @Column(name = "input_event_json", nullable = false, columnDefinition = "LONGTEXT") private String inputEventJson;
    @Lob @Column(name = "conflicting_events_json", nullable = false, columnDefinition = "LONGTEXT") private String conflictingEventsJson;
    @Column(nullable = false, length = 160) private String strategy;
    @Column(nullable = false, length = 16) private String decision;
    @Column(name = "decided_at", nullable = false) private Instant decidedAt;
    @Column(name = "state_version", nullable = false) private long stateVersion;
    protected AuditRecord() {}
    public AuditRecord(String eventId, String inputEventJson, String conflictingEventsJson, String strategy, String decision, long stateVersion) {
        this.eventId = eventId; this.inputEventJson = inputEventJson; this.conflictingEventsJson = conflictingEventsJson;
        this.strategy = strategy; this.decision = decision; this.stateVersion = stateVersion; this.decidedAt = Instant.now();
    }
}
