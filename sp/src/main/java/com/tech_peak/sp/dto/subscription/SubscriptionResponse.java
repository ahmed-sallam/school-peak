package com.tech_peak.sp.dto.subscription;

import com.tech_peak.sp.enums.PlanType;
import com.tech_peak.sp.enums.SubscriptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {

    private UUID id;
    private UUID tenantId;
    private String tenantName;
    private PlanType planType;
    private SubscriptionStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
    private Instant trialEndsAt;
    private String billingCycle;
    private BigDecimal amount;
    private String currency;
    private Instant createdAt;
    private Instant updatedAt;
}
