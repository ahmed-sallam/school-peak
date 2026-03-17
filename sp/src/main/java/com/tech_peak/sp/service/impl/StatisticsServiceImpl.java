package com.tech_peak.sp.service.impl;

import com.tech_peak.sp.dto.statistics.DashboardStatsResponse;
import com.tech_peak.sp.dto.statistics.PlanCount;
import com.tech_peak.sp.dto.statistics.TenantGrowthData;
import com.tech_peak.sp.dto.statistics.TenantStatisticsResponse;
import com.tech_peak.sp.entity.Tenant;
import com.tech_peak.sp.enums.PlanType;
import com.tech_peak.sp.enums.TenantStatus;
import com.tech_peak.sp.repository.TenantRepository;
import com.tech_peak.sp.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final TenantRepository tenantRepository;

    @Override
    public DashboardStatsResponse getDashboardOverview() {
        long totalTenants = tenantRepository.countByDeletedFalse();
        long activeTenants = tenantRepository.countByStatus(TenantStatus.ACTIVE);
        long trialTenants = tenantRepository.countByStatus(TenantStatus.TRIAL);
        long suspendedTenants = tenantRepository.countByStatus(TenantStatus.SUSPENDED);

        Instant startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay()
                .toInstant(ZoneOffset.UTC);
        long newTenantsThisMonth = tenantRepository.countNewTenantsSince(startOfMonth);

        List<PlanCount> tenantsByPlan = getTenantsByPlan();
        List<TenantGrowthData> tenantGrowth = getTenantGrowth();

        return DashboardStatsResponse.builder()
                .totalTenants(totalTenants)
                .activeTenants(activeTenants)
                .trialTenants(trialTenants)
                .suspendedTenants(suspendedTenants)
                .newTenantsThisMonth(newTenantsThisMonth)
                .tenantsByPlan(tenantsByPlan)
                .tenantGrowth(tenantGrowth)
                .build();
    }

    @Override
    public TenantStatisticsResponse getTenantStatistics(UUID tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        return TenantStatisticsResponse.builder()
                .tenantId(tenant.getId().toString())
                .tenantName(tenant.getName())
                .userCount(0)
                .studentCount(0)
                .staffCount(0)
                .storageUsed("0 MB")
                .apiCallsThisMonth(0)
                .lastActivity(tenant.getUpdatedAt())
                .build();
    }

    @Override
    public byte[] exportTenantReport(String format) {
        List<Tenant> tenants = tenantRepository.findAll();
        StringBuilder csv = new StringBuilder();
        
        csv.append("ID,Name,Slug,Status,Plan Type,Created At,Updated At\n");
        
        for (Tenant tenant : tenants) {
            csv.append(String.format("%s,%s,%s,%s,%s,%s,%s\n",
                    tenant.getId(),
                    escapeCsv(tenant.getName()),
                    tenant.getSlug(),
                    tenant.getStatus(),
                    tenant.getPlanType(),
                    tenant.getCreatedAt(),
                    tenant.getUpdatedAt()));
        }
        
        return csv.toString().getBytes();
    }

    private List<PlanCount> getTenantsByPlan() {
        List<Object[]> results = tenantRepository.countByPlanTypeGrouped();
        List<PlanCount> planCounts = new ArrayList<>();
        
        for (Object[] result : results) {
            PlanType planType = (PlanType) result[0];
            Long count = (Long) result[1];
            planCounts.add(PlanCount.builder()
                    .plan(planType.name())
                    .count(count)
                    .build());
        }
        
        return planCounts;
    }

    private List<TenantGrowthData> getTenantGrowth() {
        List<TenantGrowthData> growthData = new ArrayList<>();
        Instant now = Instant.now();
        
        for (int i = 11; i >= 0; i--) {
            Instant startOfMonth = now.minus(i, ChronoUnit.MONTHS)
                    .truncatedTo(ChronoUnit.DAYS);
            Instant endOfMonth = startOfMonth.plus(1, ChronoUnit.MONTHS);
            
            long count = tenantRepository.countNewTenantsSince(startOfMonth);
            
            String monthName = java.time.ZonedDateTime.ofInstant(startOfMonth, ZoneOffset.UTC)
                    .getMonth().name();
            
            growthData.add(TenantGrowthData.builder()
                    .month(monthName.substring(0, 3))
                    .tenants(count)
                    .build());
        }
        
        return growthData;
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
