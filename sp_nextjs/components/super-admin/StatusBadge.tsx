import { cn } from "@/lib/utils";
import type { TenantStatus, PlanType } from "@/types/super-admin/tenant";

interface StatusBadgeProps {
  status: TenantStatus;
  className?: string;
}

const statusConfig: Record<TenantStatus, { label: string; className: string }> = {
  active: {
    label: "Active",
    className: "bg-green-500/10 text-green-500 border-green-500/20",
  },
  trial: {
    label: "Trial",
    className: "bg-yellow-500/10 text-yellow-500 border-yellow-500/20",
  },
  suspended: {
    label: "Suspended",
    className: "bg-red-500/10 text-red-500 border-red-500/20",
  },
};

export function StatusBadge({ status, className }: StatusBadgeProps) {
  const config = statusConfig[status];

  return (
    <span
      className={cn(
        "inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold",
        config.className,
        className
      )}
    >
      <span className="mr-1.5 h-1.5 w-1.5 rounded-full bg-current" />
      {config.label}
    </span>
  );
}

interface PlanBadgeProps {
  plan: PlanType;
  className?: string;
}

const planConfig: Record<PlanType, { label: string; className: string }> = {
  basic: {
    label: "Basic",
    className: "bg-blue-500/10 text-blue-500 border-blue-500/20",
  },
  standard: {
    label: "Standard",
    className: "bg-purple-500/10 text-purple-500 border-purple-500/20",
  },
  premium: {
    label: "Premium",
    className: "bg-amber-500/10 text-amber-500 border-amber-500/20",
  },
};

export function PlanBadge({ plan, className }: PlanBadgeProps) {
  const config = planConfig[plan];

  return (
    <span
      className={cn(
        "inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold",
        config.className,
        className
      )}
    >
      {config.label}
    </span>
  );
}
