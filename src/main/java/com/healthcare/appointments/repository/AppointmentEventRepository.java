package com.healthcare.appointments.repository;
import com.healthcare.appointments.domain.AppointmentEvent;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AppointmentEventRepository extends JpaRepository<AppointmentEvent, Long> { Optional<AppointmentEvent> findByEventId(String eventId); }
