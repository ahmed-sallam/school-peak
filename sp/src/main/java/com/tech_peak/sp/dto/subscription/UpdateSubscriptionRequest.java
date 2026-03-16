package com.tech_peak.sp.dto.subscription;

import com.tech_peak.sp.enums.PlanType;
import com.tech_peak.sp.enums.SubscriptionStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSubscriptionRequest {

    @NotNull(message = "Plan type is required")
    private PlanType planType;

    private SubscriptionStatus status;

    private LocalDate startDate;

    private LocalDate endDate;

    private String billingCycle;

    private BigDecimal amount;

    private String currency;
}
