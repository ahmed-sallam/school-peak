"use client";

import { cn } from "@/lib/utils";
import { Check } from "lucide-react";
import { Button } from "@/components/ui/button";
import type { Module, PlanType } from "@/types/super-admin/module";
import { isModuleAvailableForPlan, PLAN_RESTRICTIONS } from "@/types/super-admin/module";

interface ModuleSelectorProps {
  modules: Module[];
  selectedModules: string[];
  planType: PlanType;
  onChange: (modules: string[]) => void;
  disabled?: boolean;
}

const planLabels: Record<PlanType, string> = {
  basic: "Basic",
  standard: "Standard",
  premium: "Premium",
};

export function ModuleSelector({
  modules,
  selectedModules,
  planType,
  onChange,
  disabled = false,
}: ModuleSelectorProps) {
  const handleToggle = (moduleCode: string) => {
    if (disabled) return;
    
    const module = modules.find((m) => m.code === moduleCode);
    if (!module || !isModuleAvailableForPlan(module, planType)) return;

    if (selectedModules.includes(moduleCode)) {
      onChange(selectedModules.filter((code) => code !== moduleCode));
    } else {
      onChange([...selectedModules, moduleCode]);
    }
  };

  const modulesByPlan = {
    basic: modules.filter((m) => m.requiredPlan === "basic"),
    standard: modules.filter((m) => m.requiredPlan === "standard"),
    premium: modules.filter((m) => m.requiredPlan === "premium"),
  };

  const isPlanRestricted = (module: Module): boolean => {
    const planLevel = PLAN_RESTRICTIONS[planType];
    return !planLevel.includes(module.requiredPlan);
  };

  return (
    <div className="space-y-6">
      {Object.entries(modulesByPlan).map(([plan, planModules]) => {
        if (planModules.length === 0) return null;
        
        const planKey = plan as PlanType;
        const isCurrentPlan = planKey === planType;
        const isHigherPlan = PLAN_RESTRICTIONS[planType].indexOf(planKey as any) < 0;

        return (
          <div key={plan} className="space-y-3">
            <div className="flex items-center gap-2">
              <span className="text-sm font-medium">{planLabels[planKey]}</span>
              {isCurrentPlan && (
                <span className="rounded-full bg-primary/10 px-2 py-0.5 text-xs text-primary">
                  Current Plan
                </span>
              )}
              {isHigherPlan && (
                <span className="rounded-full bg-muted px-2 py-0.5 text-xs text-muted-foreground">
                  Upgrade to access
                </span>
              )}
            </div>
            <div className="grid gap-3 sm:grid-cols-2">
              {planModules.map((module) => {
                const isSelected = selectedModules.includes(module.code);
                const isRestricted = isPlanRestricted(module);

                return (
                  <button
                    key={module.code}
                    type="button"
                    disabled={isRestricted || disabled}
                    onClick={() => handleToggle(module.code)}
                    className={cn(
                      "flex items-center justify-between rounded-lg border p-4 text-left transition-all",
                      isSelected && !isRestricted
                        ? "border-primary bg-primary/5"
                        : "hover:bg-muted",
                      isRestricted && "opacity-50 cursor-not-allowed",
                      disabled && "cursor-not-allowed"
                    )}
                  >
                    <div className="space-y-1">
                      <p className="font-medium">{module.name}</p>
                      {module.description && (
                        <p className="text-xs text-muted-foreground">
                          {module.description}
                        </p>
                      )}
                    </div>
                    <div
                      className={cn(
                        "flex h-5 w-5 items-center justify-center rounded border",
                        isSelected && !isRestricted
                          ? "border-primary bg-primary text-primary-foreground"
                          : "border-muted-foreground/25"
                      )}
                    >
                      {isSelected && !isRestricted && <Check className="h-3.5 w-3.5" />}
                    </div>
                  </button>
                );
              })}
            </div>
          </div>
        );
      })}
    </div>
  );
}
