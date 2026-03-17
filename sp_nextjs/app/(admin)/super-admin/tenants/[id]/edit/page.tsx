"use client";

import { use } from "react";
import { TenantForm } from "@/components/super-admin/TenantForm";
import { useTenant } from "@/hooks/super-admin/useTenants";
import { Loader2 } from "lucide-react";

interface EditTenantPageProps {
  params: Promise<{ id: string }>;
}

export default function EditTenantPage({ params }: EditTenantPageProps) {
  const { id } = use(params);
  const { tenant, isLoading, error } = useTenant(id);

  if (isLoading) {
    return (
      <div className="flex items-center justify-center py-12">
        <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
      </div>
    );
  }

  if (error || !tenant) {
    return (
      <div className="flex items-center justify-center py-12">
        <p className="text-destructive">Failed to load tenant</p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold tracking-tight">Edit Tenant</h1>
        <p className="text-muted-foreground">
          Update tenant configuration
        </p>
      </div>
      <TenantForm mode="edit" tenant={tenant} />
    </div>
  );
}
