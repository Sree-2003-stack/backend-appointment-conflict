package com.healthcare.appointments.service;

import static org.assertj.core.api.Assertions.assertThat;
import com.healthcare.appointments.domain.AppointmentEvent;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScheduleResolverTest {
    private static final Instant NINE = Instant.parse("2026-08-20T09:00:00Z");
    private AppointmentEvent event(String id, String doctor, String room, int startMinute, int endMinute) {
        return new AppointmentEvent(id, doctor, room, NINE.plusSeconds(startMinute * 60L), NINE.plusSeconds(endMinute * 60L), "patient-" + id, "fixture");
    }

    @Test void accepts_non_overlapping_appointments() {
        var result = ScheduleResolver.resolve(List.of(event("a", "d1", "r1", 0, 30), event("b", "d1", "r1", 30, 60)));
        assertThat(result.acceptedIds()).containsExactlyInAnyOrder("a", "b");
    }
    @Test void rejects_overlap_for_same_doctor_even_in_different_rooms() {
        var result = ScheduleResolver.resolve(List.of(event("a", "d1", "r1", 0, 30), event("b", "d1", "r2", 15, 45)));
        assertThat(result.acceptedIds()).containsExactly("a");
        assertThat(result.conflictsFor("b")).containsExactly("a");
    }
    @Test void rejects_overlap_for_same_room_even_with_different_doctors() {
        var result = ScheduleResolver.resolve(List.of(event("a", "d1", "r1", 0, 30), event("b", "d2", "r1", 15, 45)));
        assertThat(result.acceptedIds()).containsExactly("a");
    }
    @Test void earliest_event_id_wins_when_start_times_match() {
        var result = ScheduleResolver.resolve(List.of(event("z-event", "d1", "r1", 0, 30), event("a-event", "d1", "r2", 0, 30)));
        assertThat(result.acceptedIds()).containsExactly("a-event");
        assertThat(result.conflictsFor("z-event")).containsExactly("a-event");
    }
    @Test void late_arrival_converges_to_same_schedule_as_historical_replay() {
        var later = event("later", "d1", "r1", 30, 60);
        var earlier = event("earlier", "d1", "r1", 0, 45);
        var live = ScheduleResolver.resolve(List.of(later, earlier));
        var replay = ScheduleResolver.resolve(List.of(earlier, later));
        assertThat(live.acceptedIds()).containsExactly("earlier");
        assertThat(live.acceptedIds()).isEqualTo(replay.acceptedIds());
        assertThat(live.conflicts()).isEqualTo(replay.conflicts());
    }
    @Test void one_event_can_block_multiple_resources_without_creating_an_overlap() {
        var first = event("first", "d1", "r1", 0, 30);
        var doctorConflict = event("doctor", "d1", "r2", 10, 20);
        var roomConflict = event("room", "d2", "r1", 10, 20);
        var independent = event("independent", "d2", "r2", 10, 20);
        var result = ScheduleResolver.resolve(List.of(first, doctorConflict, roomConflict, independent));
        assertThat(result.acceptedIds()).containsExactlyInAnyOrder("first", "independent");
    }
}
