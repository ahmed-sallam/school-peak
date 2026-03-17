import axios from "axios";
import type {
  Tenant,
  CreateTenantRequest,
  UpdateTenantRequest,
  StatusChangeRequest,
  TenantFilterParams,
  PaginatedResponse,
} from "@/types/super-admin/tenant";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/v1";

function getClient() {
  return axios.create({
    baseURL: `${API_BASE_URL}/super-admin`,
    headers: { "Content-Type": "application/json" },
    withCredentials: true,
  });
}

export const tenantService = {
  async getTenants(params: TenantFilterParams): Promise<PaginatedResponse<Tenant>> {
    const client = getClient();
    const { data } = await client.get<PaginatedResponse<Tenant>>("/tenants", { params });
    return data;
  },

  async getTenantById(id: string): Promise<Tenant> {
    const client = getClient();
    const { data } = await client.get<Tenant>(`/tenants/${id}`);
    return data;
  },

  async createTenant(tenant: CreateTenantRequest): Promise<Tenant> {
    const client = getClient();
    const { data } = await client.post<Tenant>("/tenants", tenant);
    return data;
  },

  async updateTenant(id: string, tenant: UpdateTenantRequest): Promise<Tenant> {
    const client = getClient();
    const { data } = await client.put<Tenant>(`/tenants/${id}`, tenant);
    return data;
  },

  async deleteTenant(id: string): Promise<void> {
    const client = getClient();
    await client.delete(`/tenants/${id}`);
  },

  async updateTenantStatus(id: string, statusChange: StatusChangeRequest): Promise<Tenant> {
    const client = getClient();
    const { data } = await client.patch<Tenant>(`/tenants/${id}/status`, statusChange);
    return data;
  },

  async updateTenantModules(id: string, enabledModules: string[]): Promise<Tenant> {
    const client = getClient();
    const { data } = await client.put<Tenant>(`/tenants/${id}/modules`, { enabledModules });
    return data;
  },
};
