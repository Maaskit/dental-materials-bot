package com.medical.bot.medicalbot.service;

import com.medical.bot.medicalbot.dto.CreateProcedureRecordRequest;
import com.medical.bot.medicalbot.dto.MaterialResponse;
import com.medical.bot.medicalbot.dto.MaterialUsageRequest;
import com.medical.bot.medicalbot.dto.MaterialUsageResponse;
import com.medical.bot.medicalbot.dto.PatientResponse;
import com.medical.bot.medicalbot.dto.ProcedureRecordResponse;
import com.medical.bot.medicalbot.dto.ProcedureResponse;
import com.medical.bot.medicalbot.dto.UpdateProcedureRecordRequest;
import com.medical.bot.medicalbot.entity.DentalProcedure;
import com.medical.bot.medicalbot.entity.MaterialUsage;
import com.medical.bot.medicalbot.entity.ProcedureMaterial;
import com.medical.bot.medicalbot.entity.ProcedureRecord;
import com.medical.bot.medicalbot.repository.DentalProcedureRepository;
import com.medical.bot.medicalbot.repository.ProcedureMaterialRepository;
import com.medical.bot.medicalbot.repository.ProcedureRecordRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
public class ProcedureService {

    private final DentalProcedureRepository procedureRepository;
    private final ProcedureMaterialRepository procedureMaterialRepository;
    private final ProcedureRecordRepository procedureRecordRepository;

    public ProcedureService(
            DentalProcedureRepository procedureRepository,
            ProcedureMaterialRepository procedureMaterialRepository,
            ProcedureRecordRepository procedureRecordRepository
    ) {
        this.procedureRepository = procedureRepository;
        this.procedureMaterialRepository = procedureMaterialRepository;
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

        return procedureMaterialRepository.findByProcedureId(procedure.getId())
                .stream()
                .map(item -> new MaterialResponse(
                        item.getMaterial().getId(),
                        item.getMaterial().getName(),
                        item.getMaterial().getUnit().name(),
                        item.getNormQuantity()
                ))
                .toList();
    }

    @Transactional
    public ProcedureRecordResponse createProcedureRecord(CreateProcedureRecordRequest request) {

        DentalProcedure procedure = procedureRepository.findById(request.procedureId())
                .orElseThrow(() -> new EntityNotFoundException("Манипуляция не найдена"));

        ProcedureRecord record = new ProcedureRecord();

        record.setPatientNumber(request.patientNumber());
        record.setProcedure(procedure);
        record.setPerformedAt(LocalDateTime.now());

        updateMaterials(record, request.materials());

        return mapRecord(procedureRecordRepository.save(record));
    }

    @Transactional(readOnly = true)
    public List<ProcedureRecordResponse> getAllRecords() {

        return procedureRecordRepository.findAllByOrderByPerformedAtDesc()
                .stream()
                .map(this::mapRecord)
                .toList();
    }

    // Список пациентов с количеством записей
    @Transactional(readOnly = true)
    public List<PatientResponse> getAllPatients() {

        Map<Integer, List<ProcedureRecord>> patients =
                procedureRecordRepository.findAllByOrderByPerformedAtDesc()
                        .stream()
                        .collect(Collectors.groupingBy(
                                ProcedureRecord::getPatientNumber,
                                TreeMap::new,
                                Collectors.toList()
                        ));

        return patients.entrySet()
                .stream()
                .map(entry -> new PatientResponse(
                        entry.getKey(),
                        (long) entry.getValue().size(),
                        entry.getValue().get(0).getPerformedAt()
                ))
                .toList();
    }

    // Все записи выбранного пациента
    @Transactional(readOnly = true)
    public List<ProcedureRecordResponse> getPatientRecords(
            Integer patientNumber
    ) {

        return procedureRecordRepository
                .findByPatientNumberOrderByPerformedAtDesc(patientNumber)
                .stream()
                .map(this::mapRecord)
                .toList();
    }

    // Изменение использованных материалов
    @Transactional
    public ProcedureRecordResponse updateProcedureRecord(
            Long recordId,
            UpdateProcedureRecordRequest request
    ) {

        ProcedureRecord record = procedureRecordRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("Запись не найдена"));

        updateMaterials(record, request.materials());

        return mapRecord(record);
    }

    // Удаление одной записи
    @Transactional
    public void deleteProcedureRecord(Long recordId) {

        ProcedureRecord record = procedureRecordRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("Запись не найдена"));

        procedureRecordRepository.delete(record);
    }

    // Удаление пациента вместе со всеми его записями
    @Transactional
    public void deletePatient(Integer patientNumber) {

        List<ProcedureRecord> records =
                procedureRecordRepository
                        .findByPatientNumberOrderByPerformedAtDesc(patientNumber);

        if (records.isEmpty()) {
            throw new EntityNotFoundException("Пациент не найден");
        }

        procedureRecordRepository.deleteAll(records);
    }

    private void updateMaterials(
            ProcedureRecord record,
            List<MaterialUsageRequest> requestedItems
    ) {
        List<ProcedureMaterial> procedureMaterials =
                procedureMaterialRepository.findByProcedureId(
                        record.getProcedure().getId()
                );

        Map<Long, MaterialUsageRequest> requestedMaterials = new HashMap<>();

        for (MaterialUsageRequest item : requestedItems) {
            if (item.quantity().signum() < 0) {
                throw new IllegalArgumentException(
                        "Количество не может быть отрицательным"
                );
            }

            if (requestedMaterials.put(item.materialId(), item) != null) {
                throw new IllegalArgumentException(
                        "Материал указан несколько раз"
                );
            }
        }

        Set<Long> allowedIds = procedureMaterials.stream()
                .map(item -> item.getMaterial().getId())
                .collect(Collectors.toSet());

        if (!requestedMaterials.keySet().equals(allowedIds)) {
            throw new IllegalArgumentException(
                    "Необходимо передать все материалы выбранной манипуляции"
            );
        }

        Map<Long, MaterialUsage> existingUsages =
                record.getMaterialUsages().stream()
                        .collect(Collectors.toMap(
                                usage -> usage.getMaterial().getId(),
                                Function.identity()
                        ));

        for (ProcedureMaterial procedureMaterial : procedureMaterials) {
            Long materialId = procedureMaterial.getMaterial().getId();

            MaterialUsage usage = existingUsages.get(materialId);

            if (usage == null) {
                usage = new MaterialUsage();
                usage.setProcedureRecord(record);
                usage.setMaterial(procedureMaterial.getMaterial());
                record.getMaterialUsages().add(usage);
            }

            usage.setQuantity(
                    requestedMaterials.get(materialId).quantity()
            );
        }
    }

    // Преобразование сущности в DTO
    private ProcedureRecordResponse mapRecord(ProcedureRecord record) {

        List<MaterialUsageResponse> materials =
                record.getMaterialUsages()
                        .stream()
                        .map(usage -> new MaterialUsageResponse(
                                usage.getMaterial().getId(),
                                usage.getMaterial().getName(),
                                usage.getMaterial().getUnit().name(),
                                usage.getQuantity()
                        ))
                        .toList();

        return new ProcedureRecordResponse(
                record.getId(),
                record.getPatientNumber(),
                record.getProcedure().getName(),
                record.getPerformedAt(),
                materials
        );
    }
}
