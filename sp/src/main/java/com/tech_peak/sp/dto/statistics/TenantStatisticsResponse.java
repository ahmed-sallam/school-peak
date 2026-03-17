package com.tech_peak.sp.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantStatisticsResponse {

    private String tenantId;
    private String tenantName;
    private long userCount;
    private long studentCount;
    private long staffCount;
    private String storageUsed;
    private long apiCallsThisMonth;
    private Instant lastActivity;
}
