package com.healthcare.appointments.service;

import com.healthcare.appointments.domain.AppointmentEvent;
import java.util.*;

/** Pure deterministic resolver.  Arrival order never participates in a decision. */
public final class ScheduleResolver {
    private ScheduleResolver() {}
    public static Resolution resolve(Collection<AppointmentEvent> events) {
        List<AppointmentEvent> ordered = events.stream()
                .sorted(Comparator.comparing(AppointmentEvent::getStartTime).thenComparing(AppointmentEvent::getEventId))
                .toList();
        List<AppointmentEvent> accepted = new ArrayList<>();
        Map<String, List<String>> conflicts = new HashMap<>();
        for (AppointmentEvent candidate : ordered) {
            List<String> blockers = accepted.stream().filter(winner -> conflicts(candidate, winner))
                    .map(AppointmentEvent::getEventId).sorted().toList();
            if (blockers.isEmpty()) accepted.add(candidate);
            else conflicts.put(candidate.getEventId(), blockers);
        }
        Set<String> ids = accepted.stream().map(AppointmentEvent::getEventId).collect(java.util.stream.Collectors.toSet());
        return new Resolution(ids, conflicts, accepted);
    }
    private static boolean conflicts(AppointmentEvent left, AppointmentEvent right) {
        boolean resourceMatches = left.getDoctorId().equals(right.getDoctorId()) || left.getRoomId().equals(right.getRoomId());
        boolean overlaps = left.getStartTime().isBefore(right.getEndTime()) && right.getStartTime().isBefore(left.getEndTime());
        return resourceMatches && overlaps;
    }
    public record Resolution(Set<String> acceptedIds, Map<String, List<String>> conflicts, List<AppointmentEvent> accepted) {
        public boolean isAccepted(AppointmentEvent event) { return acceptedIds.contains(event.getEventId()); }
        public List<String> conflictsFor(String eventId) { return conflicts.getOrDefault(eventId, List.of()); }
    }
}
