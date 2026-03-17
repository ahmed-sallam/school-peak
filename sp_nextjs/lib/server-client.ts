import { cookies } from "next/headers";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/v1";

export async function getAuthToken(): Promise<string | undefined> {
  const cookieStore = await cookies();
  return cookieStore.get("auth_token")?.value;
}

export async function createServerClient() {
  const token = await getAuthToken();
  
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
  };
  
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  return {
    baseUrl: API_BASE_URL,
    headers,
    async get<T>(path: string) {
      const res = await fetch(`${API_BASE_URL}${path}`, {
        headers,
        credentials: "include",
      });
      if (!res.ok) {
        throw new Error(`HTTP error! status: ${res.status}`);
      }
      return res.json() as Promise<T>;
    },
    async post<T>(path: string, body?: unknown) {
      const res = await fetch(`${API_BASE_URL}${path}`, {
        method: "POST",
        headers,
        body: body ? JSON.stringify(body) : undefined,
        credentials: "include",
      });
      if (!res.ok) {
        throw new Error(`HTTP error! status: ${res.status}`);
      }
      return res.json() as Promise<T>;
    },
    async put<T>(path: string, body?: unknown) {
      const res = await fetch(`${API_BASE_URL}${path}`, {
        method: "PUT",
        headers,
        body: body ? JSON.stringify(body) : undefined,
        credentials: "include",
      });
      if (!res.ok) {
        throw new Error(`HTTP error! status: ${res.status}`);
      }
      return res.json() as Promise<T>;
    },
    async delete(path: string) {
      const res = await fetch(`${API_BASE_URL}${path}`, {
        method: "DELETE",
        headers,
        credentials: "include",
      });
      if (!res.ok) {
        throw new Error(`HTTP error! status: ${res.status}`);
      }
    },
  };
}

export async function createSuperAdminServerClient() {
  const client = await createServerClient();
  return {
    ...client,
    get<T>(path: string) {
      return client.get<T>(`/super-admin${path}`);
    },
    post<T>(path: string, body?: unknown) {
      return client.post<T>(`/super-admin${path}`, body);
    },
    put<T>(path: string, body?: unknown) {
      return client.put<T>(`/super-admin${path}`, body);
    },
    delete(path: string) {
      return client.delete(`/super-admin${path}`);
    },
  };
}
