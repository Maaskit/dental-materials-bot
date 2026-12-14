package com.medical.bot.medicalbot.dto;

import java.math.BigDecimal;

public record MaterialUsageResponse(
        Long materialId,
        String materialName,
        String unit,
        BigDecimal quantity
) {
}
