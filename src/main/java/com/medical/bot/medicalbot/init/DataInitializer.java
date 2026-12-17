package com.medical.bot.medicalbot.init;

import com.medical.bot.medicalbot.entity.DentalProcedure;
import com.medical.bot.medicalbot.entity.Material;
import com.medical.bot.medicalbot.entity.MaterialUnit;
import com.medical.bot.medicalbot.entity.ProcedureMaterial;
import com.medical.bot.medicalbot.repository.DentalProcedureRepository;
import com.medical.bot.medicalbot.repository.MaterialRepository;
import com.medical.bot.medicalbot.repository.ProcedureMaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final DentalProcedureRepository procedureRepository;
    private final MaterialRepository materialRepository;
    private final ProcedureMaterialRepository procedureMaterialRepository;

    @Override
    @Transactional
    public void run(String... args) {

        DentalProcedure hygiene = procedureRepository
                .findByName("Гигиеническая чистка зубов")
                .orElseGet(() -> {
                    DentalProcedure procedure = new DentalProcedure();
                    procedure.setName("Гигиеническая чистка зубов");
                    procedure.setActive(true);
                    return procedureRepository.save(procedure);
                });

        addMaterial(hygiene, "Маска", "1", MaterialUnit.PIECE);
        addMaterial(hygiene, "Перчатки", "1", MaterialUnit.PAIR);
        addMaterial(hygiene, "Слюноотсос", "1", MaterialUnit.PIECE);
        addMaterial(hygiene, "Салфетка", "1", MaterialUnit.PIECE);
        addMaterial(hygiene, "Насадка для скейлера", "0.3", MaterialUnit.PIECE);

        // Три отдельные пасты для полировки
        addMaterial(hygiene, "Паста \"Полир-Паст-Z+F\"", "0.1", MaterialUnit.GRAM);
        addMaterial(hygiene, "Паста \"Полир-Паст-Z+W\"", "0.1", MaterialUnit.GRAM);
        addMaterial(hygiene, "Паста \"Полир-Паст-Z\"", "0.1", MaterialUnit.GRAM);

        DentalProcedure caries = procedureRepository
                .findByName("Лечение кариеса")
                .orElseGet(() -> {
                    DentalProcedure procedure = new DentalProcedure();
                    procedure.setName("Лечение кариеса");
                    procedure.setActive(true);
                    return procedureRepository.save(procedure);
                });

        addMaterial(caries, "Бор алмазный", "0.25", MaterialUnit.PIECE);
        addMaterial(caries, "Бор твердосплавный", "0.25", MaterialUnit.PIECE);
        addMaterial(caries, "Наконечник микромоторный", "0.001", MaterialUnit.PIECE);
        addMaterial(caries, "Наконечник турбинный", "0.001", MaterialUnit.PIECE);
        addMaterial(caries, "Ватные валики", "4", MaterialUnit.PIECE);
        addMaterial(caries, "Гель для протравливания", "0.1", MaterialUnit.MILLILITER);
        addMaterial(caries, "Аппликатор", "1", MaterialUnit.PIECE);
        addMaterial(caries, "TOKUYAMA BOND FORCE", "0.1", MaterialUnit.GRAM);
        addMaterial(caries, "Набор смотровой стоматологический", "0.0005", MaterialUnit.PIECE);
        addMaterial(caries, "Маска", "1", MaterialUnit.PIECE);
        addMaterial(caries, "Перчатки", "1", MaterialUnit.PAIR);
        addMaterial(caries, "Салфетка", "1", MaterialUnit.PIECE);
        addMaterial(caries, "Слюноотсос", "1", MaterialUnit.PIECE);
        addMaterial(caries, "Бумага артикулирующая", "1", MaterialUnit.PIECE);
        addMaterial(caries, "Матрица", "1", MaterialUnit.PIECE);
        addMaterial(caries, "Полоски шлифовальные", "1", MaterialUnit.PIECE);
        addMaterial(caries, "ОМИХРОМА СИРИУС", "0.2", MaterialUnit.GRAM);
        addMaterial(caries, "ОМИХРОМА БЛОКЕР", "0.2", MaterialUnit.GRAM);
        addMaterial(caries, "GC Fuji IX GP", "0.3", MaterialUnit.GRAM);
        addMaterial(caries, "ESTELITE UNIVERSAL FLOW Medium A3.5", "0.2", MaterialUnit.GRAM);
        addMaterial(caries, "ESTELITE sigma QUICK A1", "0.2", MaterialUnit.GRAM);
        addMaterial(caries, "ESTELITE sigma QUICK A2", "0.2", MaterialUnit.GRAM);
        addMaterial(caries, "ESTELITE sigma QUICK A3", "0.2", MaterialUnit.GRAM);
        addMaterial(caries, "ESTELITE sigma QUICK A3.5", "0.2", MaterialUnit.GRAM);
        addMaterial(caries, "ESTELITE sigma QUICK OA3", "0.2", MaterialUnit.GRAM);
        addMaterial(caries, "ESTELITE sigma QUICK OPA2", "0.2", MaterialUnit.GRAM);
        addMaterial(caries, "ESTELITE FLOW QUICK A2", "0.2", MaterialUnit.GRAM);
        addMaterial(caries, "ESTELITE FLOW QUICK OA3", "0.2", MaterialUnit.GRAM);
    }

    private void addMaterial(
            DentalProcedure procedure,
            String name,
            String quantity,
            MaterialUnit unit
    ) {

        Material material = materialRepository.findByName(name)
                .orElseGet(() -> {
                    Material newMaterial = new Material();
                    newMaterial.setName(name);
                    newMaterial.setUnit(unit);
                    return materialRepository.save(newMaterial);
                });

        boolean alreadyExists = procedureMaterialRepository
                .findByProcedureId(procedure.getId())
                .stream()
                .anyMatch(pm ->
                        pm.getMaterial().getId().equals(material.getId())
                );

        if (!alreadyExists) {
            ProcedureMaterial procedureMaterial = new ProcedureMaterial();
            procedureMaterial.setProcedure(procedure);
            procedureMaterial.setMaterial(material);
            procedureMaterial.setNormQuantity(new BigDecimal(quantity));

            procedureMaterialRepository.save(procedureMaterial);
        }
    }
}



