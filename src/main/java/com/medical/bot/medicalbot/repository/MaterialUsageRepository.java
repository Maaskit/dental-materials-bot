package com.medical.bot.medicalbot.repository;

import com.medical.bot.medicalbot.entity.MaterialUsage;
import org.springframework.data.jpa.repository.JpaRepository;


import com.medical.bot.medicalbot.dto.MaterialReportResponse;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MaterialUsageRepository
        extends JpaRepository<MaterialUsage, Long> {

    @Query("""
            SELECT new com.medical.bot.medicalbot.dto.MaterialReportResponse(
                m.name,
                m.unit,
                SUM(mu.quantity)
            )
            FROM MaterialUsage mu
            JOIN mu.material m
            JOIN mu.procedureRecord pr
            WHERE pr.performedAt >= :start
              AND pr.performedAt < :end
            GROUP BY m.id, m.name, m.unit
            ORDER BY m.name
            """)
    List<MaterialReportResponse> getMonthlyReport(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
