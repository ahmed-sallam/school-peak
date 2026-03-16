package com.tech_peak.sp.controller;

import com.tech_peak.sp.dto.ApiResponse;
import com.tech_peak.sp.dto.module.ModuleResponse;
import com.tech_peak.sp.dto.module.UpdateTenantModulesRequest;
import com.tech_peak.sp.service.ModuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/super-admin")
@RequiredArgsConstructor
@Tag(name = "Module Management", description = "Super Admin module operations")
public class ModuleController {

    private final ModuleService moduleService;

    @GetMapping("/modules")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasRole('VIEWER')")
    @Operation(summary = "Get All Modules", description = "Get all system modules")
    public ResponseEntity<ApiResponse<List<ModuleResponse>>> getAllModules() {
        return ResponseEntity.ok(ApiResponse.success(moduleService.getAllModules()));
    }

    @GetMapping("/modules/active")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasRole('VIEWER')")
    @Operation(summary = "Get Active Modules", description = "Get all active system modules")
    public ResponseEntity<ApiResponse<List<ModuleResponse>>> getActiveModules() {
        return ResponseEntity.ok(ApiResponse.success(moduleService.getActiveModules()));
    }

    @GetMapping("/modules/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasRole('VIEWER')")
    @Operation(summary = "Get Module", description = "Get module by ID")
    public ResponseEntity<ApiResponse<ModuleResponse>> getModuleById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(moduleService.getModuleById(id)));
    }

    @GetMapping("/modules/plan/{planType}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasRole('VIEWER')")
    @Operation(summary = "Get Modules by Plan", description = "Get modules available for a specific plan")
    public ResponseEntity<ApiResponse<List<ModuleResponse>>> getModulesByPlan(
            @PathVariable String planType) {
        return ResponseEntity.ok(ApiResponse.success(moduleService.getModulesForPlan(planType)));
    }

    @GetMapping("/tenants/{tenantId}/modules")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasRole('VIEWER')")
    @Operation(summary = "Get Tenant Modules", description = "Get enabled modules for a tenant")
    public ResponseEntity<ApiResponse<List<ModuleResponse>>> getTenantModules(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(ApiResponse.success(moduleService.getTenantEnabledModules(tenantId)));
    }

    @PutMapping("/tenants/{tenantId}/modules")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    @Operation(summary = "Update Tenant Modules", description = "Update enabled modules for a tenant")
    public ResponseEntity<ApiResponse<Void>> updateTenantModules(
            @PathVariable UUID tenantId,
            @Valid @RequestBody UpdateTenantModulesRequest request) {
        moduleService.updateTenantModules(tenantId, request);
        return ResponseEntity.ok(ApiResponse.success("Tenant modules updated successfully", null));
    }
}
