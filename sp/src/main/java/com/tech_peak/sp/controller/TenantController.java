package com.tech_peak.sp.controller;

import com.tech_peak.sp.annotation.Auditable;
import com.tech_peak.sp.dto.ApiResponse;
import com.tech_peak.sp.dto.tenant.*;
import com.tech_peak.sp.service.TenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/super-admin/tenants")
@RequiredArgsConstructor
@Tag(name = "Tenant Management", description = "Super Admin tenant operations")
public class TenantController {

    private final TenantService tenantService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    @Auditable(action = "CREATE", entityType = "Tenant")
    @Operation(summary = "Create Tenant", description = "Create a new tenant with automatic schema provisioning")
    public ResponseEntity<ApiResponse<TenantResponse>> createTenant(@Valid @RequestBody CreateTenantRequest request) {
        TenantResponse response = tenantService.createTenant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Tenant created successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasRole('VIEWER')")
    @Operation(summary = "List Tenants", description = "Get all tenants with pagination and filtering")
    public ResponseEntity<ApiResponse<Page<TenantResponse>>> listTenants(TenantFilterRequest filter) {
        Page<TenantResponse> tenants = tenantService.listTenants(filter);
        return ResponseEntity.ok(ApiResponse.success(tenants));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasRole('VIEWER')")
    @Operation(summary = "Get Tenant", description = "Get tenant by ID")
    public ResponseEntity<ApiResponse<TenantResponse>> getTenant(@PathVariable UUID id) {
        TenantResponse response = tenantService.getTenantById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    @Auditable(action = "UPDATE", entityType = "Tenant")
    @Operation(summary = "Update Tenant", description = "Update tenant configuration")
    public ResponseEntity<ApiResponse<TenantResponse>> updateTenant(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTenantRequest request) {
        TenantResponse response = tenantService.updateTenant(id, request);
        return ResponseEntity.ok(ApiResponse.success("Tenant updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Auditable(action = "DELETE", entityType = "Tenant")
    @Operation(summary = "Delete Tenant", description = "Soft delete a tenant")
    public ResponseEntity<ApiResponse<Void>> deleteTenant(@PathVariable UUID id) {
        tenantService.deleteTenant(id);
        return ResponseEntity.ok(ApiResponse.success("Tenant deleted successfully", null));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    @Auditable(action = "STATUS_CHANGE", entityType = "Tenant")
    @Operation(summary = "Update Status", description = "Update tenant status")
    public ResponseEntity<ApiResponse<TenantResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusChangeRequest request) {
        TenantResponse response = tenantService.updateStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Status updated successfully", response));
    }

    @GetMapping("/validate/slug")
    @Operation(summary = "Validate Slug", description = "Check if slug is available")
    public ResponseEntity<ApiResponse<Boolean>> validateSlug(@RequestParam String slug) {
        boolean valid = tenantService.validateSlug(slug);
        return ResponseEntity.ok(ApiResponse.success(valid));
    }

    @GetMapping("/validate/domain")
    @Operation(summary = "Validate Domain", description = "Check if custom domain is available")
    public ResponseEntity<ApiResponse<Boolean>> validateDomain(@RequestParam String domain) {
        boolean valid = tenantService.validateCustomDomain(domain);
        return ResponseEntity.ok(ApiResponse.success(valid));
    }
}
