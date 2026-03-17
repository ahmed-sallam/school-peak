package com.tech_peak.sp.security;

import java.util.UUID;

public class TenantContext {

    private static final ThreadLocal<UUID> currentTenant = new ThreadLocal<>();
    private static final ThreadLocal<String> currentTenantSlug = new ThreadLocal<>();

    public static void setTenantId(UUID tenantId) {
        currentTenant.set(tenantId);
    }

    public static UUID getTenantId() {
        return currentTenant.get();
    }

    public static void setTenantSlug(String slug) {
        currentTenantSlug.set(slug);
    }

    public static String getTenantSlug() {
        return currentTenantSlug.get();
    }

    public static void clear() {
        currentTenant.remove();
        currentTenantSlug.remove();
    }
}
