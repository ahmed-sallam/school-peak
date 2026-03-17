"use client";

import { useState, useEffect, useCallback } from "react";
import { moduleService } from "@/services/super-admin/moduleService";
import type { Module } from "@/types/super-admin/module";

export function useModules(enabled: boolean = true) {
  const [modules, setModules] = useState<Module[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const fetchModules = useCallback(async () => {
    if (!enabled) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await moduleService.getModules();
      setModules(result);
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to fetch modules"));
    } finally {
      setIsLoading(false);
    }
  }, [enabled]);

  useEffect(() => {
    fetchModules();
  }, [fetchModules]);

  return {
    modules,
    isLoading,
    error,
    refresh: fetchModules,
  };
}
