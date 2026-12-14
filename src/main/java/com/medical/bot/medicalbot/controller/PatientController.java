package com.medical.bot.medicalbot.controller;

import com.medical.bot.medicalbot.dto.PatientResponse;
import com.medical.bot.medicalbot.dto.ProcedureRecordResponse;
import com.medical.bot.medicalbot.service.ProcedureService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final ProcedureService procedureService;

    public PatientController(ProcedureService procedureService) {
        this.procedureService = procedureService;
    }

    @GetMapping
    public List<PatientResponse> getAllPatients() {
        return procedureService.getAllPatients();
    }

    @GetMapping("/{patientNumber}/records")
    public List<ProcedureRecordResponse> getPatientRecords(@PathVariable Integer patientNumber) {
        return procedureService.getPatientRecords(patientNumber);
    }

    @DeleteMapping("/{patientNumber}")
    public void deletePatient(@PathVariable Integer patientNumber) {
        procedureService.deletePatient(patientNumber);
    }
}