package com.tech_peak.sp.controller;

import com.tech_peak.sp.dto.ApiResponse;
import com.tech_peak.sp.dto.statistics.DashboardStatsResponse;
import com.tech_peak.sp.dto.statistics.TenantStatisticsResponse;
import com.tech_peak.sp.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/super-admin")
@RequiredArgsConstructor
@Tag(name = "Statistics & Reports", description = "Super Admin statistics and reporting endpoints")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/dashboard/overview")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasRole('VIEWER')")
    @Operation(summary = "Dashboard Overview", description = "Get dashboard statistics overview")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardOverview() {
        DashboardStatsResponse stats = statisticsService.getDashboardOverview();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/tenants/{tenantId}/statistics")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasRole('VIEWER')")
    @Operation(summary = "Tenant Statistics", description = "Get statistics for a specific tenant")
    public ResponseEntity<ApiResponse<TenantStatisticsResponse>> getTenantStatistics(
            @PathVariable UUID tenantId) {
        TenantStatisticsResponse stats = statisticsService.getTenantStatistics(tenantId);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/reports/export")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    @Operation(summary = "Export Report", description = "Export tenant data as CSV")
    public ResponseEntity<byte[]> exportReport(
            @RequestParam(defaultValue = "csv") String format) {
        byte[] data = statisticsService.exportTenantReport(format);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "tenants-report.csv");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }
}
