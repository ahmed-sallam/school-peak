package com.tech_peak.sp.controller;

import com.tech_peak.sp.dto.ApiResponse;
import com.tech_peak.sp.dto.subscription.SubscriptionResponse;
import com.tech_peak.sp.dto.subscription.UpdateSubscriptionRequest;
import com.tech_peak.sp.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/super-admin")
@RequiredArgsConstructor
@Tag(name = "Subscription Management", description = "Super Admin subscription operations")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/tenants/{tenantId}/subscription")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasRole('VIEWER')")
    @Operation(summary = "Get Subscription", description = "Get subscription details for a tenant")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getSubscription(@PathVariable UUID tenantId) {
        SubscriptionResponse subscription = subscriptionService.getSubscriptionByTenantId(tenantId);
        return ResponseEntity.ok(ApiResponse.success(subscription));
    }

    @PutMapping("/tenants/{tenantId}/subscription")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    @Operation(summary = "Update Subscription", description = "Update subscription for a tenant")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> updateSubscription(
            @PathVariable UUID tenantId,
            @Valid @RequestBody UpdateSubscriptionRequest request) {
        SubscriptionResponse subscription = subscriptionService.updateSubscription(tenantId, request);
        return ResponseEntity.ok(ApiResponse.success("Subscription updated successfully", subscription));
    }

    @PostMapping("/tenants/{tenantId}/subscription")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    @Operation(summary = "Create Subscription", description = "Create new subscription for a tenant")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> createSubscription(
            @PathVariable UUID tenantId,
            @Valid @RequestBody UpdateSubscriptionRequest request) {
        SubscriptionResponse subscription = subscriptionService.createSubscription(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Subscription created successfully", subscription));
    }

    @GetMapping("/tenants/{tenantId}/subscription/history")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasRole('VIEWER')")
    @Operation(summary = "Get Subscription History", description = "Get subscription history for a tenant")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getSubscriptionHistory(@PathVariable UUID tenantId) {
        List<SubscriptionResponse> history = subscriptionService.getSubscriptionHistory(tenantId);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @DeleteMapping("/tenants/{tenantId}/subscription")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Cancel Subscription", description = "Cancel subscription for a tenant")
    public ResponseEntity<ApiResponse<Void>> cancelSubscription(@PathVariable UUID tenantId) {
        subscriptionService.cancelSubscription(tenantId);
        return ResponseEntity.ok(ApiResponse.success("Subscription cancelled successfully", null));
    }
}
