"use server";

import { createSuperAdminServerClient } from "@/lib/server-client";
import type { User } from "@/types/auth";

export async function getCurrentUser(): Promise<User | null> {
  try {
    const client = await createSuperAdminServerClient();
    const user = await client.get<User>("/auth/me");
    return user;
  } catch {
    return null;
  }
}

export async function logoutServer(): Promise<void> {
  try {
    const client = await createSuperAdminServerClient();
    await client.post("/auth/logout");
  } catch {
    // Ignore errors during logout
  }
}
