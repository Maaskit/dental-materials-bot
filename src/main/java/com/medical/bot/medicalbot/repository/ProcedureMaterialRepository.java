package com.medical.bot.medicalbot.repository;

import com.medical.bot.medicalbot.entity.ProcedureMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProcedureMaterialRepository extends JpaRepository<ProcedureMaterial, Long> {
    List<ProcedureMaterial> findByProcedureId(Long procedureId);
}
