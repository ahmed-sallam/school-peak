"use server";

import axios from "axios";
import { setAuthCookie, deleteAuthCookie } from "@/lib/session";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/v1";

interface LoginResponse {
  token: string;
  requiresMfa: boolean;
  message?: string;
}

export async function loginAction(email: string): Promise<{ requiresMfa: boolean; message?: string }> {
  const client = axios.create({
    baseURL: `${API_BASE_URL}/super-admin`,
    headers: { "Content-Type": "application/json" },
    withCredentials: true,
  });

  try {
    const { data } = await client.post<LoginResponse>("/auth/login", { email });
    return { requiresMfa: data.requiresMfa, message: data.message };
  } catch (error) {
    if (axios.isAxiosError(error) && error.response) {
      throw new Error(error.response.data.message || "Login failed");
    }
    throw new Error("Login failed");
  }
}

export async function verifyOtpAction(email: string, otp: string): Promise<void> {
  const client = axios.create({
    baseURL: `${API_BASE_URL}/super-admin`,
    headers: { "Content-Type": "application/json" },
    withCredentials: true,
  });

  try {
    const { data } = await client.post<{ token: string }>("/auth/verify-otp", { email, otp });
    await setAuthCookie(data.token);
  } catch (error) {
    if (axios.isAxiosError(error) && error.response) {
      throw new Error(error.response.data.message || "Verification failed");
    }
    throw new Error("Verification failed");
  }
}

export async function logoutAction(): Promise<void> {
  const client = axios.create({
    baseURL: `${API_BASE_URL}/super-admin`,
    headers: { "Content-Type": "application/json" },
    withCredentials: true,
  });

  try {
    await client.post("/auth/logout");
  } catch {
    // Ignore errors
  } finally {
    await deleteAuthCookie();
  }
}
