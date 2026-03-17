export interface Module {
  id: string;
  code: string;
  name: string;
  description?: string;
  isActive: boolean;
  requiredPlan: "basic" | "standard" | "premium";
}

export type PlanType = "basic" | "standard" | "premium";

export const PLAN_RESTRICTIONS: Record<PlanType, Module["requiredPlan"][]> = {
  basic: ["basic"],
  standard: ["basic", "standard"],
  premium: ["basic", "standard", "premium"],
};

export function isModuleAvailableForPlan(module: Module, plan: PlanType): boolean {
  const planLevel: Module["requiredPlan"][] = PLAN_RESTRICTIONS[plan];
  return planLevel.includes(module.requiredPlan);
}

export function getAvailableModulesForPlan(modules: Module[], plan: PlanType): Module[] {
  return modules.filter((module) => isModuleAvailableForPlan(module, plan));
}
