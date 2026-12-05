package com.medical.bot.medicalbot.repository;

import com.medical.bot.medicalbot.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialRepository extends JpaRepository<Material, Long> {
}