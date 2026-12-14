package com.medical.bot.medicalbot.dto;

import java.time.LocalDateTime;

public record PatientResponse(
        Integer patientNumber,
        Long procedureCount,
        LocalDateTime lastVisit
) {
}