"use client";

import { useState, useEffect, useCallback } from "react";
import { statisticsService } from "@/services/super-admin/statisticsService";
import type { DashboardStats, TenantStatistics } from "@/types/super-admin/statistics";

export function useDashboardStats(enabled: boolean = true) {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const fetchStats = useCallback(async () => {
    if (!enabled) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await statisticsService.getDashboardOverview();
      setStats(result);
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to fetch stats"));
    } finally {
      setIsLoading(false);
    }
  }, [enabled]);

  useEffect(() => {
    fetchStats();
  }, [fetchStats]);

  return {
    stats,
    isLoading,
    error,
    refresh: fetchStats,
  };
}

export function useTenantStatistics(tenantId: string, enabled: boolean = true) {
  const [stats, setStats] = useState<TenantStatistics | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const fetchStats = useCallback(async () => {
    if (!enabled || !tenantId) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await statisticsService.getTenantStatistics(tenantId);
      setStats(result);
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to fetch tenant stats"));
    } finally {
      setIsLoading(false);
    }
  }, [enabled, tenantId]);

  useEffect(() => {
    fetchStats();
  }, [fetchStats]);

  return {
    stats,
    isLoading,
    error,
    refresh: fetchStats,
  };
}
