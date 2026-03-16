package com.tech_peak.sp.service;

import com.tech_peak.sp.dto.module.ModuleResponse;
import com.tech_peak.sp.dto.module.UpdateTenantModulesRequest;

import java.util.List;
import java.util.UUID;

public interface ModuleService {

    List<ModuleResponse> getAllModules();

    List<ModuleResponse> getActiveModules();

    ModuleResponse getModuleById(UUID id);

    ModuleResponse getModuleByCode(String code);

    List<ModuleResponse> getModulesForPlan(String planType);

    void updateTenantModules(UUID tenantId, UpdateTenantModulesRequest request);

    List<ModuleResponse> getTenantEnabledModules(UUID tenantId);
}
