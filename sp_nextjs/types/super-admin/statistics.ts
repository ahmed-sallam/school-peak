export interface DashboardStats {
  totalTenants: number;
  activeTenants: number;
  trialTenants: number;
  suspendedTenants: number;
  newTenantsThisMonth: number;
  tenantsByPlan: PlanCount[];
  tenantGrowth?: TenantGrowthData[];
}

export interface PlanCount {
  plan: string;
  count: number;
}

export interface TenantStatistics {
  tenantId: string;
  tenantName: string;
  userCount: number;
  studentCount: number;
  staffCount: number;
  storageUsed: string;
  apiCallsThisMonth: number;
  lastActivity: string;
}

export interface TenantGrowthData {
  month: string;
  tenants: number;
}
