package com.medical.bot.medicalbot.repository;

import com.medical.bot.medicalbot.entity.DentalProcedure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DentalProcedureRepository
        extends JpaRepository<DentalProcedure, Long> {

    List<DentalProcedure> findByActiveTrue();
    Optional<DentalProcedure> findByName(String name);
}