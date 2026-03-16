package com.tech_peak.sp.service.impl;

import com.tech_peak.sp.dto.module.ModuleResponse;
import com.tech_peak.sp.dto.module.UpdateTenantModulesRequest;
import com.tech_peak.sp.entity.Module;
import com.tech_peak.sp.entity.Tenant;
import com.tech_peak.sp.enums.PlanType;
import com.tech_peak.sp.exception.ApiException;
import com.tech_peak.sp.repository.ModuleRepository;
import com.tech_peak.sp.repository.TenantRepository;
import com.tech_peak.sp.service.ModuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModuleServiceImpl implements ModuleService {

    private final ModuleRepository moduleRepository;
    private final TenantRepository tenantRepository;

    @Override
    public List<ModuleResponse> getAllModules() {
        return moduleRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ModuleResponse> getActiveModules() {
        return moduleRepository.findByIsActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ModuleResponse getModuleById(UUID id) {
        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Module not found with ID: " + id));
        return mapToResponse(module);
    }

    @Override
    public ModuleResponse getModuleByCode(String code) {
        Module module = moduleRepository.findByCode(code)
                .orElseThrow(() -> ApiException.notFound("Module not found with code: " + code));
        return mapToResponse(module);
    }

    @Override
    public List<ModuleResponse> getModulesForPlan(String planType) {
        PlanType plan = PlanType.valueOf(planType.toUpperCase());
        return moduleRepository.findByIsActiveTrueAndRequiredPlanLessThanEqual(plan).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateTenantModules(UUID tenantId, UpdateTenantModulesRequest request) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> ApiException.notFound("Tenant not found with ID: " + tenantId));

        PlanType tenantPlan = tenant.getPlanType();
        List<String> enabledModules = request.getEnabledModules();
        List<String> validModules = new ArrayList<>();

        for (String moduleCode : enabledModules) {
            Module module = moduleRepository.findByCode(moduleCode)
                    .orElseThrow(() -> ApiException.badRequest("Invalid module code: " + moduleCode));

            if (!module.getIsActive()) {
                throw ApiException.badRequest("Module is not active: " + moduleCode);
            }

            if (module.getRequiredPlan().ordinal() > tenantPlan.ordinal()) {
                throw ApiException.badRequest(
                        String.format("Module '%s' requires %s plan or higher. Current plan: %s",
                                module.getName(), module.getRequiredPlan(), tenantPlan));
            }

            validModules.add(moduleCode);
        }

        tenant.setEnabledModules(validModules);
        tenantRepository.save(tenant);

        log.info("Updated modules for tenant {}: {}", tenantId, validModules);
    }

    @Override
    public List<ModuleResponse> getTenantEnabledModules(UUID tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> ApiException.notFound("Tenant not found with ID: " + tenantId));

        List<String> enabledCodes = tenant.getEnabledModules();
        if (enabledCodes == null || enabledCodes.isEmpty()) {
            return new ArrayList<>();
        }

        return enabledCodes.stream()
                .map(moduleRepository::findByCode)
                .filter(opt -> opt.isPresent())
                .map(opt -> mapToResponse(opt.get()))
                .collect(Collectors.toList());
    }

    private ModuleResponse mapToResponse(Module module) {
        return ModuleResponse.builder()
                .id(module.getId())
                .code(module.getCode())
                .name(module.getName())
                .description(module.getDescription())
                .isActive(module.getIsActive())
                .requiredPlan(module.getRequiredPlan())
                .build();
    }
}
