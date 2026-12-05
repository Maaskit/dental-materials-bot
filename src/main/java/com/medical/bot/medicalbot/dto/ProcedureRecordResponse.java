package com.medical.bot.medicalbot.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ProcedureRecordResponse(
        Long id,
        Integer patientNumber,
        String procedureName,
        LocalDateTime performedAt,
        List<MaterialUsageResponse> materials
) {
}
