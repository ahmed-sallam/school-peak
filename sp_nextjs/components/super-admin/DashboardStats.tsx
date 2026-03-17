import { cn } from "@/lib/utils";
import {
  Building2,
  Users,
  Clock,
  AlertCircle,
  TrendingUp,
  TrendingDown,
} from "lucide-react";
import type { DashboardStats as DashboardStatsType } from "@/types/super-admin/statistics";

interface DashboardStatsProps {
  stats: DashboardStatsType | null;
  isLoading?: boolean;
  className?: string;
}

interface StatCardProps {
  title: string;
  value: string | number;
  change?: string;
  changeType?: "positive" | "negative" | "neutral";
  icon: React.ComponentType<{ className?: string }>;
}

function StatCard({ title, value, change, changeType = "neutral", icon: Icon }: StatCardProps) {
  return (
    <div className="rounded-lg border bg-card p-6 shadow-sm">
      <div className="flex items-center justify-between">
        <p className="text-sm font-medium text-muted-foreground">{title}</p>
        <Icon className="h-4 w-4 text-muted-foreground" />
      </div>
      <div className="mt-2">
        <p className="text-2xl font-bold">{value}</p>
        {change && (
          <p
            className={cn(
              "text-xs",
              changeType === "positive" && "text-green-500",
              changeType === "negative" && "text-red-500",
              changeType === "neutral" && "text-muted-foreground"
            )}
          >
            {changeType === "positive" && <TrendingUp className="mr-1 inline h-3 w-3" />}
            {changeType === "negative" && <TrendingDown className="mr-1 inline h-3 w-3" />}
            {change}
          </p>
        )}
      </div>
    </div>
  );
}

export function DashboardStats({ stats, isLoading, className }: DashboardStatsProps) {
  if (isLoading) {
    return (
      <div className={cn("grid gap-4 md:grid-cols-2 lg:grid-cols-4", className)}>
        {[...Array(4)].map((_, i) => (
          <div key={i} className="animate-pulse rounded-lg border bg-card p-6">
            <div className="h-4 w-24 rounded bg-muted" />
            <div className="mt-2 h-8 w-16 rounded bg-muted" />
          </div>
        ))}
      </div>
    );
  }

  if (!stats) {
    return null;
  }

  const statCards: StatCardProps[] = [
    {
      title: "Total Tenants",
      value: stats.totalTenants,
      change: `${stats.newTenantsThisMonth} new this month`,
      changeType: "positive",
      icon: Building2,
    },
    {
      title: "Active Tenants",
      value: stats.activeTenants,
      change: `${Math.round((stats.activeTenants / stats.totalTenants) * 100)}% of total`,
      changeType: "neutral",
      icon: Users,
    },
    {
      title: "Trial Tenants",
      value: stats.trialTenants,
      change: `${Math.round((stats.trialTenants / stats.totalTenants) * 100)}% of total`,
      changeType: "neutral",
      icon: Clock,
    },
    {
      title: "Suspended",
      value: stats.suspendedTenants,
      change: `${Math.round((stats.suspendedTenants / stats.totalTenants) * 100)}% of total`,
      changeType: stats.suspendedTenants > 0 ? "negative" : "neutral",
      icon: AlertCircle,
    },
  ];

  return (
    <div className={cn("grid gap-4 md:grid-cols-2 lg:grid-cols-4", className)}>
      {statCards.map((stat) => (
        <StatCard key={stat.title} {...stat} />
      ))}
    </div>
  );
}
