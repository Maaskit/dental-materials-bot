package com.medical.bot.medicalbot.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MaterialUsageRequest(

        @NotNull
        Long materialId,

        @NotNull
        @DecimalMin("0.000")
        BigDecimal quantity
) {
}
