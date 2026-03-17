"use client";

import { useState, useEffect, useCallback } from "react";
import { tenantService } from "@/services/super-admin/tenantService";
import type { Tenant, TenantFilterParams, PaginatedResponse } from "@/types/super-admin/tenant";

interface UseTenantsOptions {
  initialParams?: TenantFilterParams;
  enabled?: boolean;
}

export function useTenants(options: UseTenantsOptions = {}) {
  const { initialParams = {}, enabled = true } = options;

  const [data, setData] = useState<PaginatedResponse<Tenant> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);
  const [params, setParams] = useState<TenantFilterParams>({
    page: 0,
    size: 20,
    ...initialParams,
  });

  const fetchTenants = useCallback(async () => {
    if (!enabled) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await tenantService.getTenants(params);
      setData(result);
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to fetch tenants"));
    } finally {
      setIsLoading(false);
    }
  }, [enabled, params]);

  useEffect(() => {
    fetchTenants();
  }, [fetchTenants]);

  const updateParams = useCallback((newParams: Partial<TenantFilterParams>) => {
    setParams((prev) => ({ ...prev, ...newParams, page: newParams.page ?? 0 }));
  }, []);

  const refresh = useCallback(() => {
    fetchTenants();
  }, [fetchTenants]);

  return {
    tenants: data?.content ?? [],
    totalElements: data?.totalElements ?? 0,
    totalPages: data?.totalPages ?? 0,
    currentPage: data?.number ?? 0,
    pageSize: data?.size ?? 20,
    isLoading,
    error,
    params,
    updateParams,
    refresh,
  };
}

export function useTenant(id: string, enabled: boolean = true) {
  const [tenant, setTenant] = useState<Tenant | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const fetchTenant = useCallback(async () => {
    if (!enabled || !id) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await tenantService.getTenantById(id);
      setTenant(result);
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to fetch tenant"));
    } finally {
      setIsLoading(false);
    }
  }, [enabled, id]);

  useEffect(() => {
    fetchTenant();
  }, [fetchTenant]);

  const updateTenant = useCallback(async (updates: Partial<Tenant>) => {
    if (!id) return;
    const updated = await tenantService.updateTenant(id, updates);
    setTenant(updated);
    return updated;
  }, [id]);

  const updateStatus = useCallback(async (status: string, reason?: string) => {
    if (!id) return;
    const updated = await tenantService.updateTenantStatus(id, { status: status as any, reason });
    setTenant(updated);
    return updated;
  }, [id]);

  const remove = useCallback(async () => {
    if (!id) return;
    await tenantService.deleteTenant(id);
  }, [id]);

  return {
    tenant,
    isLoading,
    error,
    updateTenant,
    updateStatus,
    remove,
    refresh: fetchTenant,
  };
}
