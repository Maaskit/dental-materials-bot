package com.medical.bot.medicalbot.service;

import com.medical.bot.medicalbot.dto.CreateProcedureRecordRequest;
import com.medical.bot.medicalbot.dto.MaterialResponse;
import com.medical.bot.medicalbot.dto.MaterialUsageRequest;
import com.medical.bot.medicalbot.dto.MaterialUsageResponse;
import com.medical.bot.medicalbot.dto.ProcedureRecordResponse;
import com.medical.bot.medicalbot.dto.ProcedureResponse;
import com.medical.bot.medicalbot.entity.DentalProcedure;
import com.medical.bot.medicalbot.entity.MaterialUsage;
import com.medical.bot.medicalbot.entity.ProcedureMaterial;
import com.medical.bot.medicalbot.entity.ProcedureRecord;
import com.medical.bot.medicalbot.repository.DentalProcedureRepository;
import com.medical.bot.medicalbot.repository.MaterialRepository;
import com.medical.bot.medicalbot.repository.ProcedureMaterialRepository;
import com.medical.bot.medicalbot.repository.ProcedureRecordRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProcedureService {

    private final DentalProcedureRepository procedureRepository;
    private final ProcedureMaterialRepository procedureMaterialRepository;
    private final MaterialRepository materialRepository;
    private final ProcedureRecordRepository procedureRecordRepository;

    public ProcedureService(
            DentalProcedureRepository procedureRepository,
            ProcedureMaterialRepository procedureMaterialRepository,
            MaterialRepository materialRepository,
            ProcedureRecordRepository procedureRecordRepository
    ) {
        this.procedureRepository = procedureRepository;
        this.procedureMaterialRepository = procedureMaterialRepository;
        this.materialRepository = materialRepository;
        this.procedureRecordRepository = procedureRecordRepository;
    }

    public List<ProcedureResponse> getAllProcedures() {

        return procedureRepository.findByActiveTrue()
                .stream()
                .map(procedure -> new ProcedureResponse(
                        procedure.getId(),
                        procedure.getName()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialResponse> getProcedureMaterials(Long procedureId) {

        DentalProcedure procedure = procedureRepository.findById(procedureId)
                .orElseThrow(() -> new EntityNotFoundException("Манипуляция не найдена"));

        List<ProcedureMaterial> materials = procedureMaterialRepository.findByProcedureId(procedure.getId());

        return materials.stream()
                .map(item -> new MaterialResponse(
                        item.getMaterial().getId(),
                        item.getMaterial().getName(),
                        item.getMaterial().getUnit().name(),
                        item.getNormQuantity()
                ))
                .toList();
    }

    @Transactional
    public ProcedureRecordResponse createProcedureRecord(
            CreateProcedureRecordRequest request
    ) {

        DentalProcedure procedure = procedureRepository
                .findById(request.procedureId())
                .orElseThrow(() -> new EntityNotFoundException("Манипуляция не найдена"));

        List<ProcedureMaterial> procedureMaterials = procedureMaterialRepository.findByProcedureId(procedure.getId());

        Map<Long, ProcedureMaterial> allowedMaterials =
                procedureMaterials.stream()
                        .collect(Collectors.toMap(
                                item -> item.getMaterial().getId(),
                                Function.identity()
                        ));

        Map<Long, MaterialUsageRequest> requestedMaterials = new HashMap<>();

        for (MaterialUsageRequest item : request.materials()) {
            if (requestedMaterials.put(item.materialId(), item) != null) {
                throw new IllegalArgumentException("Материал указан несколько раз");
            }
        }

        if (!requestedMaterials.keySet().equals(allowedMaterials.keySet())) {
            throw new IllegalArgumentException("Необходимо передать все материалы выбранной манипуляции");
        }

        ProcedureRecord record = new ProcedureRecord();
        record.setPatientNumber(request.patientNumber());
        record.setProcedure(procedure);
        record.setPerformedAt(LocalDateTime.now());

        for (ProcedureMaterial procedureMaterial : procedureMaterials) {

            Long materialId = procedureMaterial.getMaterial().getId();

            MaterialUsageRequest requested = requestedMaterials.get(materialId);

            MaterialUsage usage = new MaterialUsage();
            usage.setProcedureRecord(record);
            usage.setMaterial(procedureMaterial.getMaterial());
            usage.setQuantity(requested.quantity());

            record.getMaterialUsages().add(usage);
        }

        ProcedureRecord savedRecord = procedureRecordRepository.save(record);

        List<MaterialUsageResponse> materials =
                savedRecord.getMaterialUsages().stream()
                        .map(usage -> new MaterialUsageResponse(
                                usage.getMaterial().getName(),
                                usage.getMaterial().getUnit().name(),
                                usage.getQuantity()
                        ))
                        .toList();

        return new ProcedureRecordResponse(
                savedRecord.getId(),
                savedRecord.getPatientNumber(),
                savedRecord.getProcedure().getName(),
                savedRecord.getPerformedAt(),
                materials
        );
    }

    @Transactional(readOnly = true)
    public List<ProcedureRecordResponse> getAllRecords() {

        return procedureRecordRepository.findAllByOrderByPerformedAtDesc()
                .stream()
                .map(record -> new ProcedureRecordResponse(
                        record.getId(),
                        record.getPatientNumber(),
                        record.getProcedure().getName(),
                        record.getPerformedAt(),
                        record.getMaterialUsages().stream()
                                .map(usage -> new MaterialUsageResponse(
                                        usage.getMaterial().getName(),
                                        usage.getMaterial().getUnit().name(),
                                        usage.getQuantity()
                                ))
                                .toList()
                ))
                .toList();
    }
}
