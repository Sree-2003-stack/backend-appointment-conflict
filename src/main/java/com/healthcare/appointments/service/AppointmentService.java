package com.healthcare.appointments.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthcare.appointments.api.BookingEventRequest;
import com.healthcare.appointments.api.DecisionResponse;
import com.healthcare.appointments.api.StateResponse;
import com.healthcare.appointments.domain.*;
import com.healthcare.appointments.repository.*;
import jakarta.transaction.Transactional;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class AppointmentService {
    private static final String STRATEGY = "GLOBAL_GREEDY_ORDER_BY_START_TIME_THEN_EVENT_ID";
    private final AppointmentEventRepository events;
    private final StateSnapshotRepository snapshots;
    private final AuditRecordRepository audits;
    private final ObjectMapper mapper;

    public AppointmentService(AppointmentEventRepository events, StateSnapshotRepository snapshots, AuditRecordRepository audits, ObjectMapper mapper) {
        this.events = events; this.snapshots = snapshots; this.audits = audits; this.mapper = mapper;
    }

    @Transactional
    public synchronized DecisionResponse ingest(BookingEventRequest request) {
        if (!request.startTime().isBefore(request.endTime())) throw new InvalidAppointmentException("start_time must be before end_time");
        Optional<AppointmentEvent> previous = events.findByEventId(request.eventId());
        if (previous.isPresent()) {
            AppointmentEvent event = previous.get();
            long version = snapshots.findTopByOrderByVersionDesc().map(StateSnapshot::getVersion).orElse(0L);
            return new DecisionResponse(event.isAccepted() ? "accepted" : "rejected", true, version, List.of(), "Replay skipped; event_id is already recorded.");
        }

        AppointmentEvent incoming = events.save(new AppointmentEvent(request.eventId(), request.doctorId(), request.roomId(),
                request.startTime(), request.endTime(), request.patientId(), request.source()));
        List<AppointmentEvent> allEvents = events.findAll();
        ScheduleResolver.Resolution resolution = ScheduleResolver.resolve(allEvents);
        allEvents.forEach(event -> event.setAccepted(resolution.isAccepted(event)));
        events.saveAll(allEvents);

        List<StateResponse.AppointmentView> acceptedViews = resolution.accepted().stream().map(this::toView).toList();
        StateSnapshot snapshot = snapshots.saveAndFlush(new StateSnapshot(write(acceptedViews)));
        long version = snapshot.getVersion();
        audits.saveAll(allEvents.stream().map(event -> new AuditRecord(event.getEventId(), write(toView(event)),
                write(resolution.conflictsFor(event.getEventId())), STRATEGY,
                resolution.isAccepted(event) ? "accepted" : "rejected", version)).toList());

        boolean accepted = resolution.isAccepted(incoming);
        return new DecisionResponse(accepted ? "accepted" : "rejected", false, version,
                resolution.conflictsFor(incoming.getEventId()), accepted ? "Appointment accepted." : "Appointment conflicts with an earlier-priority appointment.");
    }

    @Transactional
    public StateResponse stateAt(long version) {
        StateSnapshot snapshot = snapshots.findById(version).orElseThrow(() -> new StateNotFoundException(version));
        try {
            List<StateResponse.AppointmentView> appointments = mapper.readValue(snapshot.getAppointmentsJson(), new TypeReference<>() {});
            return new StateResponse(snapshot.getVersion(), snapshot.getCreatedAt(), appointments);
        } catch (Exception exception) { throw new IllegalStateException("Stored snapshot cannot be decoded", exception); }
    }
    private StateResponse.AppointmentView toView(AppointmentEvent event) {
        return new StateResponse.AppointmentView(event.getEventId(), event.getDoctorId(), event.getRoomId(), event.getStartTime(),
                event.getEndTime(), event.getPatientId(), event.getSource());
    }
    private String write(Object value) {
        try { return mapper.writeValueAsString(value); }
        catch (Exception exception) { throw new IllegalStateException("Cannot serialize audit data", exception); }
    }
    public static class InvalidAppointmentException extends RuntimeException { public InvalidAppointmentException(String message) { super(message); } }
    public static class StateNotFoundException extends RuntimeException { public StateNotFoundException(long version) { super("No state exists at version " + version); } }
}
