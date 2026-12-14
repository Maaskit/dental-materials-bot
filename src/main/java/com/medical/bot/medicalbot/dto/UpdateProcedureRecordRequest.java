package com.medical.bot.medicalbot.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record UpdateProcedureRecordRequest(

        @NotEmpty
        List<@Valid MaterialUsageRequest> materials
) {
}