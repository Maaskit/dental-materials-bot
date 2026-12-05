package com.medical.bot.medicalbot.repository;

import com.medical.bot.medicalbot.entity.ProcedureRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ProcedureRecordRepository
        extends JpaRepository<ProcedureRecord, Long> {

    List<ProcedureRecord> findByPerformedAtBetweenOrderByPerformedAtDesc(
            LocalDateTime start,
            LocalDateTime end
    );

    List<ProcedureRecord> findAllByOrderByPerformedAtDesc();
}
