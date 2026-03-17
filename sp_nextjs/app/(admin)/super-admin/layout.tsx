"use client";

import { AdminSidebar } from "@/components/shared/admin/AdminSidebar";
import { AdminHeader } from "@/components/shared/admin/AdminHeader";
import { AdminAuthGuard } from "@/components/shared/admin/AdminAuthGuard";

interface SuperAdminLayoutProps {
  children: React.ReactNode;
}

export default function SuperAdminLayout({ children }: SuperAdminLayoutProps) {
  return (
    <AdminAuthGuard>
      <div className="flex h-screen overflow-hidden">
        <AdminSidebar />
        <div className="flex flex-1 flex-col overflow-hidden">
          <AdminHeader />
          <main className="flex-1 overflow-y-auto bg-background p-6">
            {children}
          </main>
        </div>
      </div>
    </AdminAuthGuard>
  );
}
