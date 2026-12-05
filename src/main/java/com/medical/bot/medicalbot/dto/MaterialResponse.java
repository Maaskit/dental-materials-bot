package com.medical.bot.medicalbot.dto;

import java.math.BigDecimal;

public record MaterialResponse(
        Long id,
        String name,
        String unit,
        BigDecimal normQuantity
) {
}

