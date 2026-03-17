import axios from "axios";
import type { Module } from "@/types/super-admin/module";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/v1";

function getClient() {
  return axios.create({
    baseURL: `${API_BASE_URL}/super-admin`,
    headers: { "Content-Type": "application/json" },
    withCredentials: true,
  });
}

export const moduleService = {
  async getModules(): Promise<Module[]> {
    const client = getClient();
    const { data } = await client.get<Module[]>("/modules");
    return data;
  },

  async getModuleByCode(code: string): Promise<Module> {
    const client = getClient();
    const { data } = await client.get<Module>(`/modules/${code}`);
    return data;
  },
};
