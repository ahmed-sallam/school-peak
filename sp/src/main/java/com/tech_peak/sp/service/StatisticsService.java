package com.tech_peak.sp.service;

import com.tech_peak.sp.dto.statistics.DashboardStatsResponse;
import com.tech_peak.sp.dto.statistics.TenantStatisticsResponse;

import java.util.UUID;

public interface StatisticsService {

    DashboardStatsResponse getDashboardOverview();

    TenantStatisticsResponse getTenantStatistics(UUID tenantId);

    byte[] exportTenantReport(String format);
}
