package com.medical.bot.medicalbot.dto;

import com.medical.bot.medicalbot.entity.MaterialUnit;

import java.math.BigDecimal;

public record MaterialReportResponse(
        String materialName,
        MaterialUnit unit,
        BigDecimal totalQuantity
) {
}

