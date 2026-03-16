package com.tech_peak.sp.repository;

import com.tech_peak.sp.entity.Module;
import com.tech_peak.sp.enums.PlanType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ModuleRepository extends JpaRepository<Module, UUID> {

    Optional<Module> findByCode(String code);

    List<Module> findByIsActiveTrue();

    List<Module> findByIsActiveTrueAndRequiredPlanLessThanEqual(PlanType planType);

    boolean existsByCode(String code);
}
