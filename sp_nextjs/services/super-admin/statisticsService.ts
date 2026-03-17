import axios from "axios";
import type { DashboardStats, TenantStatistics } from "@/types/super-admin/statistics";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/v1";

function getClient() {
  return axios.create({
    baseURL: `${API_BASE_URL}/super-admin`,
    headers: { "Content-Type": "application/json" },
    withCredentials: true,
  });
}

interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
}

export const statisticsService = {
  async getDashboardOverview(): Promise<DashboardStats> {
    const client = getClient();
    const response = await client.get<ApiResponse<DashboardStats>>("/dashboard/overview");
    return response.data.data;
  },

  async getTenantStatistics(tenantId: string): Promise<TenantStatistics> {
    const client = getClient();
    const response = await client.get<ApiResponse<TenantStatistics>>(`/tenants/${tenantId}/statistics`);
    return response.data.data;
  },

  async exportReport(format: string = "csv"): Promise<Blob> {
    const client = getClient();
    const response = await client.get(`/reports/export?format=${format}`, {
      responseType: "blob",
    });
    return response.data;
  },
};
