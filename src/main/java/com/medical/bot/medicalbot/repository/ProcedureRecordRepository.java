package com.medical.bot.medicalbot.repository;

import com.medical.bot.medicalbot.entity.ProcedureRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProcedureRecordRepository
        extends JpaRepository<ProcedureRecord, Long> {

    List<ProcedureRecord> findByPerformedAtBetweenOrderByPerformedAtDesc(
            java.time.LocalDateTime start,
            java.time.LocalDateTime end
    );

    List<ProcedureRecord> findAllByOrderByPerformedAtDesc();

    List<ProcedureRecord> findByPatientNumberOrderByPerformedAtDesc(
            Integer patientNumber
    );
}
