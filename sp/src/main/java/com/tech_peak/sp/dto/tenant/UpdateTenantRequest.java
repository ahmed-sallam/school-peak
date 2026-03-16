package com.tech_peak.sp.dto.tenant;

import com.tech_peak.sp.enums.PlanType;
import com.tech_peak.sp.enums.TenantStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTenantRequest {

    private String name;
    private String customDomain;
    private PlanType planType;
    private String logoUrl;
    private String faviconUrl;
    private String primaryColor;
    private String secondaryColor;
    private List<String> enabledModules;
}
