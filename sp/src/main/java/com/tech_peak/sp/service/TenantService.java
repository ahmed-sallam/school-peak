package com.tech_peak.sp.service;

import com.tech_peak.sp.dto.tenant.*;
import com.tech_peak.sp.entity.Tenant;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface TenantService {

    TenantResponse createTenant(CreateTenantRequest request);

    Page<TenantResponse> listTenants(TenantFilterRequest filter);

    TenantResponse getTenantById(UUID id);

    TenantResponse updateTenant(UUID id, UpdateTenantRequest request);

    void deleteTenant(UUID id);

    TenantResponse updateStatus(UUID id, StatusChangeRequest request);

    boolean validateSlug(String slug);

    boolean validateCustomDomain(String customDomain);
}
