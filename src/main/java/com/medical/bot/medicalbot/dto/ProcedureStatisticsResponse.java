package com.medical.bot.medicalbot.dto;

import java.math.BigDecimal;

public record ProcedureStatisticsResponse(
        String procedureName,
        long count,
        BigDecimal percentage
) {
}
