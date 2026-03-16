package com.tech_peak.sp.service;

import com.tech_peak.sp.dto.subscription.SubscriptionResponse;
import com.tech_peak.sp.dto.subscription.UpdateSubscriptionRequest;

import java.util.List;
import java.util.UUID;

public interface SubscriptionService {

    SubscriptionResponse getSubscriptionByTenantId(UUID tenantId);

    SubscriptionResponse updateSubscription(UUID tenantId, UpdateSubscriptionRequest request);

    List<SubscriptionResponse> getSubscriptionHistory(UUID tenantId);

    SubscriptionResponse createSubscription(UUID tenantId, UpdateSubscriptionRequest request);

    void cancelSubscription(UUID tenantId);
}
