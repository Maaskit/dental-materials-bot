package com.medical.bot.medicalbot.dto;

import java.math.BigDecimal;
import java.util.List;

public record StatisticsResponse(
        long totalAppointments,
        long uniquePatients,
        long hygieneCleanings,
        long cariesTreatments,
        BigDecimal averageAppointmentsPerDay,
        long selectedMonthAppointments,
        long previousMonthAppointments,
        long monthDifference,
        BigDecimal monthChangePercent,
        List<ProcedureStatisticsResponse> procedureDistribution
) {
}
