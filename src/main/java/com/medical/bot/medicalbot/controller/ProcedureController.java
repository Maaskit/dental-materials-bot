package com.medical.bot.medicalbot.controller;

import com.medical.bot.medicalbot.dto.CreateProcedureRecordRequest;
import com.medical.bot.medicalbot.dto.MaterialResponse;
import com.medical.bot.medicalbot.dto.ProcedureRecordResponse;
import com.medical.bot.medicalbot.dto.ProcedureResponse;
import com.medical.bot.medicalbot.dto.UpdateProcedureRecordRequest;
import com.medical.bot.medicalbot.service.ProcedureService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/procedures")
public class ProcedureController {

    private final ProcedureService procedureService;

    public ProcedureController(ProcedureService procedureService) {
        this.procedureService = procedureService;
    }

    @GetMapping
    public List<ProcedureResponse> getAllProcedures() {
        return procedureService.getAllProcedures();
    }

    @GetMapping("/{procedureId}/materials")
    public List<MaterialResponse> getProcedureMaterials(@PathVariable Long procedureId) {
        return procedureService.getProcedureMaterials(procedureId);
    }

    @GetMapping("/records")
    public List<ProcedureRecordResponse> getAllRecords() {
        return procedureService.getAllRecords();
    }

    @PostMapping("/records")
    public ProcedureRecordResponse createProcedureRecord(@Valid @RequestBody CreateProcedureRecordRequest request) {
        return procedureService.createProcedureRecord(request);
    }

    @PutMapping("/records/{recordId}")
    public ProcedureRecordResponse updateProcedureRecord(
            @PathVariable Long recordId,
            @Valid @RequestBody UpdateProcedureRecordRequest request
    ) {
        return procedureService.updateProcedureRecord(recordId, request);
    }

    @DeleteMapping("/records/{recordId}")
    public void deleteProcedureRecord(@PathVariable Long recordId) {
        procedureService.deleteProcedureRecord(recordId);
    }
}