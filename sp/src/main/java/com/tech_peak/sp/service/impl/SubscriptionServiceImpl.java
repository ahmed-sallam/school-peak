package com.tech_peak.sp.service.impl;

import com.tech_peak.sp.dto.subscription.SubscriptionResponse;
import com.tech_peak.sp.dto.subscription.UpdateSubscriptionRequest;
import com.tech_peak.sp.entity.Subscription;
import com.tech_peak.sp.entity.Tenant;
import com.tech_peak.sp.enums.SubscriptionStatus;
import com.tech_peak.sp.enums.TenantStatus;
import com.tech_peak.sp.exception.ApiException;
import com.tech_peak.sp.repository.SubscriptionRepository;
import com.tech_peak.sp.repository.TenantRepository;
import com.tech_peak.sp.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final TenantRepository tenantRepository;

    @Override
    public SubscriptionResponse getSubscriptionByTenantId(UUID tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> ApiException.notFound("Tenant not found with ID: " + tenantId));

        Subscription subscription = subscriptionRepository.findTopByTenantIdOrderByCreatedAtDesc(tenantId)
                .orElse(null);

        if (subscription == null) {
            return null;
        }

        return mapToResponse(subscription, tenant);
    }

    @Override
    @Transactional
    public SubscriptionResponse updateSubscription(UUID tenantId, UpdateSubscriptionRequest request) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> ApiException.notFound("Tenant not found with ID: " + tenantId));

        Subscription subscription = subscriptionRepository.findTopByTenantIdOrderByCreatedAtDesc(tenantId)
                .orElseGet(() -> createNewSubscription(tenant));

        if (request.getPlanType() != null) {
            subscription.setPlanType(request.getPlanType());
            tenant.setPlanType(request.getPlanType());
        }

        if (request.getStatus() != null) {
            subscription.setStatus(request.getStatus());
            
            if (request.getStatus() == SubscriptionStatus.CANCELED || request.getStatus() == SubscriptionStatus.EXPIRED) {
                tenant.setStatus(TenantStatus.SUSPENDED);
            } else if (request.getStatus() == SubscriptionStatus.ACTIVE) {
                tenant.setStatus(TenantStatus.ACTIVE);
            }
        }

        if (request.getStartDate() != null) {
            subscription.setStartDate(request.getStartDate());
        }

        if (request.getEndDate() != null) {
            subscription.setEndDate(request.getEndDate());
        }

        if (request.getBillingCycle() != null) {
            subscription.setBillingCycle(request.getBillingCycle());
        }

        if (request.getAmount() != null) {
            subscription.setAmount(request.getAmount());
        }

        if (request.getCurrency() != null) {
            subscription.setCurrency(request.getCurrency());
        }

        subscription = subscriptionRepository.save(subscription);
        tenantRepository.save(tenant);

        log.info("Updated subscription for tenant: {}", tenantId);
        return mapToResponse(subscription, tenant);
    }

    @Override
    public List<SubscriptionResponse> getSubscriptionHistory(UUID tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw ApiException.notFound("Tenant not found with ID: " + tenantId);
        }

        return subscriptionRepository.findAll().stream()
                .filter(s -> s.getTenant().getId().equals(tenantId))
                .map(s -> mapToResponse(s, s.getTenant()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SubscriptionResponse createSubscription(UUID tenantId, UpdateSubscriptionRequest request) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> ApiException.notFound("Tenant not found with ID: " + tenantId));

        Subscription subscription = Subscription.builder()
                .tenant(tenant)
                .planType(request.getPlanType())
                .status(SubscriptionStatus.ACTIVE)
                .startDate(request.getStartDate() != null ? request.getStartDate() : java.time.LocalDate.now())
                .endDate(request.getEndDate())
                .billingCycle(request.getBillingCycle() != null ? request.getBillingCycle() : "monthly")
                .amount(request.getAmount())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .build();

        tenant.setPlanType(request.getPlanType());
        tenant.setStatus(TenantStatus.ACTIVE);

        subscription = subscriptionRepository.save(subscription);
        tenantRepository.save(tenant);

        log.info("Created new subscription for tenant: {}", tenantId);
        return mapToResponse(subscription, tenant);
    }

    @Override
    @Transactional
    public void cancelSubscription(UUID tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> ApiException.notFound("Tenant not found with ID: " + tenantId));

        Subscription subscription = subscriptionRepository.findTopByTenantIdOrderByCreatedAtDesc(tenantId)
                .orElseThrow(() -> ApiException.notFound("No subscription found for tenant: " + tenantId));

        subscription.setStatus(SubscriptionStatus.CANCELED);
        subscription.setEndDate(java.time.LocalDate.now());
        
        tenant.setStatus(TenantStatus.SUSPENDED);

        subscriptionRepository.save(subscription);
        tenantRepository.save(tenant);

        log.info("Cancelled subscription for tenant: {}", tenantId);
    }

    private Subscription createNewSubscription(Tenant tenant) {
        return Subscription.builder()
                .tenant(tenant)
                .planType(tenant.getPlanType())
                .status(SubscriptionStatus.ACTIVE)
                .startDate(java.time.LocalDate.now())
                .billingCycle("monthly")
                .currency("USD")
                .build();
    }

    private SubscriptionResponse mapToResponse(Subscription subscription, Tenant tenant) {
        return SubscriptionResponse.builder()
                .id(subscription.getId())
                .tenantId(tenant.getId())
                .tenantName(tenant.getName())
                .planType(subscription.getPlanType())
                .status(subscription.getStatus())
                .startDate(subscription.getStartDate())
                .endDate(subscription.getEndDate())
                .trialEndsAt(subscription.getTrialEndsAt())
                .billingCycle(subscription.getBillingCycle())
                .amount(subscription.getAmount())
                .currency(subscription.getCurrency())
                .createdAt(subscription.getCreatedAt())
                .updatedAt(subscription.getUpdatedAt())
                .build();
    }
}
