"use client";

import { cn } from "@/lib/utils";
import type { DashboardStats } from "@/types/super-admin/statistics";

interface TenantsByPlanChartProps {
  data: DashboardStats["tenantsByPlan"] | null;
  isLoading?: boolean;
  className?: string;
}

const planColors: Record<string, string> = {
  basic: "#3b82f6",
  standard: "#8b5cf6",
  premium: "#f59e0b",
};

export function TenantsByPlanChart({ data, isLoading, className }: TenantsByPlanChartProps) {
  if (isLoading) {
    return (
      <div className={cn("rounded-lg border bg-card p-6 shadow-sm", className)}>
        <div className="animate-pulse space-y-4">
          <div className="h-4 w-32 rounded bg-muted" />
          {[...Array(3)].map((_, i) => (
            <div key={i} className="flex items-center gap-4">
              <div className="h-2 flex-1 rounded bg-muted" />
              <div className="h-4 w-8 rounded bg-muted" />
            </div>
          ))}
        </div>
      </div>
    );
  }

  if (!data || data.length === 0) {
    return (
      <div className={cn("rounded-lg border bg-card p-6 shadow-sm", className)}>
        <h3 className="text-sm font-medium">Tenants by Plan</h3>
        <p className="mt-4 text-center text-muted-foreground">No data available</p>
      </div>
    );
  }

  const total = data.reduce((sum, item) => sum + item.count, 0);

  return (
    <div className={cn("rounded-lg border bg-card p-6 shadow-sm", className)}>
      <h3 className="text-sm font-medium">Tenants by Plan</h3>
      <div className="mt-4 space-y-4">
        {data.map((item) => {
          const percentage = total > 0 ? Math.round((item.count / total) * 100) : 0;
          return (
            <div key={item.plan} className="flex items-center gap-4">
              <div className="w-16 text-sm font-medium capitalize">{item.plan}</div>
              <div className="flex-1">
                <div className="h-2 w-full rounded-full bg-secondary">
                  <div
                    className="h-2 rounded-full transition-all"
                    style={{
                      width: `${percentage}%`,
                      backgroundColor: planColors[item.plan] || "#6b7280",
                    }}
                  />
                </div>
              </div>
              <div className="w-12 text-right text-sm text-muted-foreground">
                {item.count}
              </div>
              <div className="w-10 text-right text-xs text-muted-foreground">
                {percentage}%
              </div>
            </div>
          );
        })}
      </div>
      <div className="mt-4 border-t pt-4">
        <div className="flex items-center justify-between text-sm">
          <span className="text-muted-foreground">Total</span>
          <span className="font-semibold">{total}</span>
        </div>
      </div>
    </div>
  );
}
