package com.healthcare.appointments.repository;
import com.healthcare.appointments.domain.AuditRecord;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AuditRecordRepository extends JpaRepository<AuditRecord, Long> {}
