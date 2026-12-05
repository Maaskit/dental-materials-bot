package com.medical.bot.medicalbot.init;

import com.medical.bot.medicalbot.entity.DentalProcedure;
import com.medical.bot.medicalbot.entity.Material;
import com.medical.bot.medicalbot.entity.MaterialUnit;
import com.medical.bot.medicalbot.entity.ProcedureMaterial;
import com.medical.bot.medicalbot.repository.DentalProcedureRepository;
import com.medical.bot.medicalbot.repository.MaterialRepository;
import com.medical.bot.medicalbot.repository.ProcedureMaterialRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private final MaterialRepository materialRepository;
    private final DentalProcedureRepository procedureRepository;
    private final ProcedureMaterialRepository procedureMaterialRepository;

    public DataInitializer(
            MaterialRepository materialRepository,
            DentalProcedureRepository procedureRepository,
            ProcedureMaterialRepository procedureMaterialRepository
    ) {
        this.materialRepository = materialRepository;
        this.procedureRepository = procedureRepository;
        this.procedureMaterialRepository = procedureMaterialRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (procedureRepository.count() > 0) {
            return;
        }

        DentalProcedure procedure = new DentalProcedure();
        procedure.setName("Гигиеническая чистка зубов");
        procedureRepository.save(procedure);

        addMaterial(procedure, "Маска", MaterialUnit.PIECE, "1");
        addMaterial(procedure, "Перчатки", MaterialUnit.PAIR, "1");
        addMaterial(procedure, "Слюноотсос", MaterialUnit.PIECE, "1");
        addMaterial(procedure, "Салфетка", MaterialUnit.PIECE, "1");
        addMaterial(procedure, "Насадка для скейлера", MaterialUnit.PIECE, "0.3");
        addMaterial(procedure, "Паста для полировки", MaterialUnit.GRAM, "0.1");
    }

    private void addMaterial(
            DentalProcedure procedure,
            String name,
            MaterialUnit unit,
            String norm
    ) {
        Material material = new Material();
        material.setName(name);
        material.setUnit(unit);

        materialRepository.save(material);

        ProcedureMaterial procedureMaterial = new ProcedureMaterial();
        procedureMaterial.setProcedure(procedure);
        procedureMaterial.setMaterial(material);
        procedureMaterial.setNormQuantity(new BigDecimal(norm));

        procedureMaterialRepository.save(procedureMaterial);
    }
}

