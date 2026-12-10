package com.medical.bot.medicalbot.repository;

import com.medical.bot.medicalbot.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    Optional<Material> findByName(String name);
}