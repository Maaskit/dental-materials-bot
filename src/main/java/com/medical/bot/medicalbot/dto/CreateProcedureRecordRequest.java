package com.medical.bot.medicalbot.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CreateProcedureRecordRequest(

        @NotNull
        @Positive
        Long procedureId,

        @NotNull
        @Positive
        Integer patientNumber,

        @NotEmpty
        List<@Valid MaterialUsageRequest> materials
) {
}
