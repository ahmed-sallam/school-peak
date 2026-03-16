package com.tech_peak.sp.dto.module;

import com.tech_peak.sp.enums.PlanType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModuleResponse {

    private UUID id;
    private String code;
    private String name;
    private String description;
    private Boolean isActive;
    private PlanType requiredPlan;
}
