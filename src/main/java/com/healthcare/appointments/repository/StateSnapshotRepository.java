package com.healthcare.appointments.repository;
import com.healthcare.appointments.domain.StateSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface StateSnapshotRepository extends JpaRepository<StateSnapshot, Long> {
    Optional<StateSnapshot> findTopByOrderByVersionDesc();
}
