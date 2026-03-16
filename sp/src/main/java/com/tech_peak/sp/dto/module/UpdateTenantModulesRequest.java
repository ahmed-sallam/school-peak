package com.tech_peak.sp.dto.module;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTenantModulesRequest {

    @NotEmpty(message = "Enabled modules list cannot be empty")
    private List<String> enabledModules;
}
