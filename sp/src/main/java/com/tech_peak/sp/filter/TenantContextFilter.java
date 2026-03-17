package com.tech_peak.sp.filter;

import com.tech_peak.sp.security.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TenantContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String tenantIdHeader = request.getHeader("X-Tenant-ID");
            String tenantSlugHeader = request.getHeader("X-Tenant-Slug");

            if (tenantIdHeader != null && !tenantIdHeader.isBlank()) {
                try {
                    TenantContext.setTenantId(UUID.fromString(tenantIdHeader));
                } catch (IllegalArgumentException ignored) {
                }
            }

            if (tenantSlugHeader != null && !tenantSlugHeader.isBlank()) {
                TenantContext.setTenantSlug(tenantSlugHeader);
            }

            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
