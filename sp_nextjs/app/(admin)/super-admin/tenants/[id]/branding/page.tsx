"use client";

import { use } from "react";
import Link from "next/link";
import { ArrowLeft, Loader2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { FileUpload } from "@/components/super-admin/FileUpload";
import { ColorPicker } from "@/components/super-admin/ColorPicker";
import { useTenant } from "@/hooks/super-admin/useTenants";

interface BrandingPageProps {
  params: Promise<{ id: string }>;
}

export default function BrandingPage({ params }: BrandingPageProps) {
  const { id } = use(params);
  const { tenant, isLoading, error, updateTenant } = useTenant(id);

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
      <div className="flex items-center gap-4">
        <Link href={`/super-admin/tenants/${id}`}>
          <Button variant="outline" size="icon">
            <ArrowLeft className="h-4 w-4" />
          </Button>
        </Link>
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Branding</h1>
          <p className="text-muted-foreground">
            Customize {tenant.name}&apos;s branding
          </p>
        </div>
      </div>

      <div className="grid gap-6 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle>Logo</CardTitle>
            <CardDescription>
              Upload the tenant&apos;s logo. Recommended size: 200x200px
            </CardDescription>
          </CardHeader>
          <CardContent>
            <FileUpload
              value={tenant.logoUrl}
              onChange={(url) => updateTenant({ logoUrl: url })}
              accept="image/png,image/jpeg,image/svg+xml"
              label="Logo"
            />
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Favicon</CardTitle>
            <CardDescription>
              Upload the tenant&apos;s favicon. Recommended size: 32x32px or 64x64px
            </CardDescription>
          </CardHeader>
          <CardContent>
            <FileUpload
              value={tenant.faviconUrl}
              onChange={(url) => updateTenant({ faviconUrl: url })}
              accept="image/png,image/x-icon,image/svg+xml"
              label="Favicon"
            />
          </CardContent>
        </Card>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Brand Colors</CardTitle>
          <CardDescription>
            Configure the primary and secondary colors for this tenant&apos;s portal
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-6">
          <ColorPicker
            label="Primary Color"
            value={tenant.primaryColor}
            onChange={(color) => updateTenant({ primaryColor: color })}
          />
          <ColorPicker
            label="Secondary Color"
            value={tenant.secondaryColor}
            onChange={(color) => updateTenant({ secondaryColor: color })}
          />
          
          <div className="space-y-3">
            <p className="text-sm font-medium">Preview</p>
            <div
              className="flex items-center justify-center rounded-lg p-8"
              style={{
                background: `linear-gradient(135deg, ${tenant.primaryColor}20, ${tenant.secondaryColor}20)`,
                borderColor: tenant.primaryColor,
              }}
            >
              <div
                className="rounded-lg p-4 text-center"
                style={{
                  backgroundColor: "white",
                  borderTop: `4px solid ${tenant.primaryColor}`,
                  borderBottom: `4px solid ${tenant.secondaryColor}`,
                }}
              >
                <div
                  className="text-xl font-bold mb-2"
                  style={{ color: tenant.primaryColor }}
                >
                  {tenant.name}
                </div>
                <div
                  className="text-sm"
                  style={{ color: tenant.secondaryColor }}
                >
                  School Portal
                </div>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
