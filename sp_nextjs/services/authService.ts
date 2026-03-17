"use client";

import axios from "axios";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/v1";

export const authService = {
  async login(credentials: { email: string }): Promise<{ requiresMfa: boolean; message?: string }> {
    const client = axios.create({
      baseURL: `${API_BASE_URL}/super-admin`,
      headers: { "Content-Type": "application/json" },
      withCredentials: true,
    });
    
    const { data } = await client.post("/auth/login", credentials);
    return data;
  },

  async verifyOtp(verification: { email: string; otp: string }): Promise<void> {
    const client = axios.create({
      baseURL: `${API_BASE_URL}/super-admin`,
      headers: { "Content-Type": "application/json" },
      withCredentials: true,
    });
    
    await client.post("/auth/verify-otp", verification);
  },

  async logout(): Promise<void> {
    const client = axios.create({
      baseURL: `${API_BASE_URL}/super-admin`,
      headers: { "Content-Type": "application/json" },
      withCredentials: true,
    });
    
    await client.post("/auth/logout");
  },

  async getCurrentUser() {
    const client = axios.create({
      baseURL: `${API_BASE_URL}/super-admin`,
      headers: { "Content-Type": "application/json" },
      withCredentials: true,
    });
    
    const { data } = await client.get("/auth/me");
    return data;
  },

  async refreshToken(): Promise<string> {
    const client = axios.create({
      baseURL: `${API_BASE_URL}/super-admin`,
      headers: { "Content-Type": "application/json" },
      withCredentials: true,
    });
    
    const { data } = await client.post("/auth/refresh-token");
    return data.token;
  },
};
