export type TenantStatus = "active" | "suspended" | "trial";
export type PlanType = "basic" | "standard" | "premium";

export interface Tenant {
  id: string;
  slug: string;
  customDomain?: string;
  schemaName: string;
  name: string;
  status: TenantStatus;
  planType: PlanType;
  logoUrl?: string;
  faviconUrl?: string;
  primaryColor: string;
  secondaryColor: string;
  enabledModules: string[];
  createdAt: string;
  updatedAt: string;
}

export interface CreateTenantRequest {
  name: string;
  slug: string;
  customDomain?: string;
  planType: PlanType;
  enabledModules: string[];
}

export interface UpdateTenantRequest {
  name?: string;
  customDomain?: string;
  primaryColor?: string;
  secondaryColor?: string;
  enabledModules?: string[];
}

export interface StatusChangeRequest {
  status: TenantStatus;
  reason?: string;
}

export interface TenantFilterParams {
  page?: number;
  size?: number;
  status?: TenantStatus;
  plan?: PlanType;
  search?: string;
  sortBy?: string;
  sortOrder?: "asc" | "desc";
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}
