"use client";

import { use } from "react";
import Link from "next/link";
import { ArrowLeft, Pencil, Trash2, Loader2, Palette } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { StatusBadge, PlanBadge } from "@/components/super-admin/StatusBadge";
import { ColorPicker } from "@/components/super-admin/ColorPicker";
import { useTenant } from "@/hooks/super-admin/useTenants";
import { useTenantStatistics } from "@/hooks/super-admin/useDashboardStats";
import { useModules } from "@/hooks/super-admin/useModules";

interface TenantDetailsPageProps {
  params: Promise<{ id: string }>;
}

export default function TenantDetailsPage({ params }: TenantDetailsPageProps) {
  const { id } = use(params);
  const { tenant, isLoading: tenantLoading, error } = useTenant(id);
  const { stats, isLoading: statsLoading } = useTenantStatistics(id);
  const { modules } = useModules();

  if (tenantLoading) {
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

  const enabledModules = modules.filter((m) => tenant.enabledModules.includes(m.code));

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <Link href="/super-admin/tenants">
            <Button variant="outline" size="icon">
              <ArrowLeft className="h-4 w-4" />
            </Button>
          </Link>
          <div>
            <h1 className="text-3xl font-bold tracking-tight">{tenant.name}</h1>
            <p className="text-muted-foreground">Tenant Details</p>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <Link href={`/super-admin/tenants/${id}/branding`}>
            <Button variant="outline">
              <Palette className="mr-2 h-4 w-4" />
              Branding
            </Button>
          </Link>
          <Link href={`/super-admin/tenants/${id}/edit`}>
            <Button variant="outline">
              <Pencil className="mr-2 h-4 w-4" />
              Edit
            </Button>
          </Link>
          <Button variant="destructive">
            <Trash2 className="mr-2 h-4 w-4" />
            Delete
          </Button>
        </div>
      </div>

      <div className="grid gap-6 lg:grid-cols-3">
        <div className="lg:col-span-2 space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Basic Information</CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <p className="text-sm font-medium text-muted-foreground">Slug</p>
                  <p>{tenant.slug}</p>
                </div>
                <div>
                  <p className="text-sm font-medium text-muted-foreground">Schema</p>
                  <p className="font-mono text-sm">{tenant.schemaName}</p>
                </div>
                <div>
                  <p className="text-sm font-medium text-muted-foreground">Status</p>
                  <div className="mt-1">
                    <StatusBadge status={tenant.status} />
                  </div>
                </div>
                <div>
                  <p className="text-sm font-medium text-muted-foreground">Plan</p>
                  <div className="mt-1">
                    <PlanBadge plan={tenant.planType} />
                  </div>
                </div>
                {tenant.customDomain && (
                  <div className="col-span-2">
                    <p className="text-sm font-medium text-muted-foreground">Custom Domain</p>
                    <p>{tenant.customDomain}</p>
                  </div>
                )}
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Enabled Modules</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="flex flex-wrap gap-2">
                {enabledModules.map((module) => (
                  <span
                    key={module.code}
                    className="rounded-full bg-primary/10 px-3 py-1 text-sm text-primary"
                  >
                    {module.name}
                  </span>
                ))}
              </div>
            </CardContent>
          </Card>
        </div>

        <div className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Branding</CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <ColorPicker
                label="Primary Color"
                value={tenant.primaryColor}
                onChange={() => {}}
                className="pointer-events-none"
              />
              <ColorPicker
                label="Secondary Color"
                value={tenant.secondaryColor}
                onChange={() => {}}
                className="pointer-events-none"
              />
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Statistics</CardTitle>
            </CardHeader>
            <CardContent>
              {statsLoading ? (
                <Loader2 className="h-6 w-6 animate-spin text-muted-foreground" />
              ) : stats ? (
                <div className="space-y-4">
                  <div>
                    <p className="text-sm font-medium text-muted-foreground">Users</p>
                    <p className="text-2xl font-bold">{stats.userCount}</p>
                  </div>
                  <div>
                    <p className="text-sm font-medium text-muted-foreground">Storage Used</p>
                    <p className="text-2xl font-bold">{stats.storageUsed}</p>
                  </div>
                  <div>
                    <p className="text-sm font-medium text-muted-foreground">API Calls (Monthly)</p>
                    <p className="text-2xl font-bold">{stats.apiCallsThisMonth.toLocaleString()}</p>
                  </div>
                </div>
              ) : (
                <p className="text-muted-foreground">No statistics available</p>
              )}
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Timestamps</CardTitle>
            </CardHeader>
            <CardContent className="space-y-2">
              <div>
                <p className="text-sm font-medium text-muted-foreground">Created</p>
                <p>{new Date(tenant.createdAt).toLocaleString()}</p>
              </div>
              <div>
                <p className="text-sm font-medium text-muted-foreground">Updated</p>
                <p>{new Date(tenant.updatedAt).toLocaleString()}</p>
              </div>
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}
