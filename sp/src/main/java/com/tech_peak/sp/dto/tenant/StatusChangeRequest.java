package com.tech_peak.sp.dto.tenant;

import com.tech_peak.sp.enums.TenantStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusChangeRequest {

    @NotNull(message = "Status is required")
    private TenantStatus status;

    private String reason;
}
