package com.tech_peak.sp.dto.tenant;

import com.tech_peak.sp.enums.PlanType;
import com.tech_peak.sp.enums.TenantStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantResponse {

    private UUID id;
    private String slug;
    private String customDomain;
    private String schemaName;
    private String name;
    private TenantStatus status;
    private PlanType planType;
    private String logoUrl;
    private String faviconUrl;
    private String primaryColor;
    private String secondaryColor;
    private List<String> enabledModules;
    private Instant createdAt;
    private Instant updatedAt;
}
