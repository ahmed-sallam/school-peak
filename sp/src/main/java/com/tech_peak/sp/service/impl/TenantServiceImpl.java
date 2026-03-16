package com.tech_peak.sp.service.impl;

import com.tech_peak.sp.dto.tenant.*;
import com.tech_peak.sp.entity.Tenant;
import com.tech_peak.sp.enums.TenantStatus;
import com.tech_peak.sp.exception.ApiException;
import com.tech_peak.sp.repository.TenantRepository;
import com.tech_peak.sp.service.SchemaProvisioningService;
import com.tech_peak.sp.service.TenantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepository;
    private final SchemaProvisioningService schemaProvisioningService;

    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]");

    @Override
    @Transactional
    public TenantResponse createTenant(CreateTenantRequest request) {
        log.info("Creating new tenant: {}", request.getName());

        if (tenantRepository.existsBySlug(request.getSlug())) {
            throw ApiException.conflict("Slug already exists: " + request.getSlug());
        }

        if (request.getCustomDomain() != null && tenantRepository.existsByCustomDomain(request.getCustomDomain())) {
            throw ApiException.conflict("Custom domain already exists: " + request.getCustomDomain());
        }

        String schemaName = generateSchemaName(request.getSlug());
        if (tenantRepository.existsBySchemaName(schemaName)) {
            throw ApiException.conflict("Schema name already exists");
        }

        Tenant tenant = Tenant.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .customDomain(request.getCustomDomain())
                .schemaName(schemaName)
                .status(TenantStatus.TRIAL)
                .planType(request.getPlanType())
                .enabledModules(request.getEnabledModules())
                .build();

        tenant = tenantRepository.save(tenant);

        schemaProvisioningService.createTenantSchema(schemaName);

        log.info("Tenant created successfully with ID: {}", tenant.getId());
        return mapToResponse(tenant);
    }

    @Override
    public Page<TenantResponse> listTenants(TenantFilterRequest filter) {
        Pageable pageable = filter.toPageable();
        Page<Tenant> tenants;

        if (filter.getSearch() != null && !filter.getSearch().isEmpty()) {
            tenants = tenantRepository.searchTenants(filter.getSearch(), pageable);
        } else if (filter.getStatus() != null) {
            tenants = tenantRepository.findByStatus(filter.getStatus(), pageable);
        } else if (filter.getPlanType() != null) {
            tenants = tenantRepository.findByPlanType(filter.getPlanType(), pageable);
        } else {
            tenants = tenantRepository.findAllActive(pageable);
        }

        return tenants.map(this::mapToResponse);
    }

    @Override
    public TenantResponse getTenantById(UUID id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Tenant not found with ID: " + id));
        
        if (Boolean.TRUE.equals(tenant.getDeleted())) {
            throw ApiException.notFound("Tenant not found with ID: " + id);
        }
        
        return mapToResponse(tenant);
    }

    @Override
    @Transactional
    public TenantResponse updateTenant(UUID id, UpdateTenantRequest request) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Tenant not found with ID: " + id));

        if (request.getName() != null) {
            tenant.setName(request.getName());
        }

        if (request.getCustomDomain() != null) {
            if (!request.getCustomDomain().equals(tenant.getCustomDomain()) && 
                tenantRepository.existsByCustomDomain(request.getCustomDomain())) {
                throw ApiException.conflict("Custom domain already exists");
            }
            tenant.setCustomDomain(request.getCustomDomain());
        }

        if (request.getPlanType() != null) {
            tenant.setPlanType(request.getPlanType());
        }

        if (request.getLogoUrl() != null) {
            tenant.setLogoUrl(request.getLogoUrl());
        }

        if (request.getFaviconUrl() != null) {
            tenant.setFaviconUrl(request.getFaviconUrl());
        }

        if (request.getPrimaryColor() != null) {
            tenant.setPrimaryColor(request.getPrimaryColor());
        }

        if (request.getSecondaryColor() != null) {
            tenant.setSecondaryColor(request.getSecondaryColor());
        }

        if (request.getEnabledModules() != null) {
            tenant.setEnabledModules(request.getEnabledModules());
        }

        tenant = tenantRepository.save(tenant);
        log.info("Tenant updated successfully: {}", id);
        return mapToResponse(tenant);
    }

    @Override
    @Transactional
    public void deleteTenant(UUID id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Tenant not found with ID: " + id));

        tenant.setDeleted(true);
        tenant.setDeletedAt(java.time.Instant.now());
        tenant.setStatus(TenantStatus.SUSPENDED);
        
        tenantRepository.save(tenant);
        log.info("Tenant soft deleted successfully: {}", id);
    }

    @Override
    @Transactional
    public TenantResponse updateStatus(UUID id, StatusChangeRequest request) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Tenant not found with ID: " + id));

        tenant.setStatus(request.getStatus());
        tenant = tenantRepository.save(tenant);
        
        log.info("Tenant status updated to {} for tenant: {}", request.getStatus(), id);
        return mapToResponse(tenant);
    }

    @Override
    public boolean validateSlug(String slug) {
        return slug != null && !tenantRepository.existsBySlug(slug);
    }

    @Override
    public boolean validateCustomDomain(String customDomain) {
        return customDomain == null || !tenantRepository.existsByCustomDomain(customDomain);
    }

    private String generateSchemaName(String slug) {
        String normalized = Normalizer.normalize(slug.toLowerCase(Locale.ENGLISH), Normalizer.Form.NFD);
        String slugified = NON_LATIN.matcher(normalized).replaceAll("");
        slugified = WHITESPACE.matcher(slugified).replaceAll("_");
        return "tenant_" + slugified;
    }

    private TenantResponse mapToResponse(Tenant tenant) {
        return TenantResponse.builder()
                .id(tenant.getId())
                .slug(tenant.getSlug())
                .customDomain(tenant.getCustomDomain())
                .schemaName(tenant.getSchemaName())
                .name(tenant.getName())
                .status(tenant.getStatus())
                .planType(tenant.getPlanType())
                .logoUrl(tenant.getLogoUrl())
                .faviconUrl(tenant.getFaviconUrl())
                .primaryColor(tenant.getPrimaryColor())
                .secondaryColor(tenant.getSecondaryColor())
                .enabledModules(tenant.getEnabledModules())
                .createdAt(tenant.getCreatedAt())
                .updatedAt(tenant.getUpdatedAt())
                .build();
    }
}
