"use client";

import { useState, useEffect } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useRouter } from "next/navigation";
import { ArrowLeft, Loader2 } from "lucide-react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Label } from "@/components/ui/label";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { TenantList } from "@/components/super-admin/TenantList";
import { ModuleSelector } from "@/components/super-admin/ModuleSelector";
import { ColorPicker } from "@/components/super-admin/ColorPicker";
import { useModules } from "@/hooks/super-admin/useModules";
import { tenantService } from "@/services/super-admin/tenantService";
import type { Tenant, PlanType } from "@/types/super-admin/tenant";
import type { Module } from "@/types/super-admin/module";
import { generateSlug } from "@/lib/utils";
import { createTenantSchema, updateTenantSchema, type CreateTenantInput, type UpdateTenantInput } from "@/lib/validations/tenant";

interface TenantFormProps {
  tenant?: Tenant;
  mode: "create" | "edit";
}

const planOptions: { value: PlanType; label: string; description: string }[] = [
  { value: "basic", label: "Basic", description: "Core features for small schools" },
  { value: "standard", label: "Standard", description: "Advanced features for growing schools" },
  { value: "premium", label: "Premium", description: "Full features for large institutions" },
];

export function TenantForm({ tenant, mode }: TenantFormProps) {
  const router = useRouter();
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [modules, setModules] = useState<Module[]>([]);
  
  const { modules: availableModules, isLoading: modulesLoading } = useModules();

  const formSchema = mode === "create" ? createTenantSchema : updateTenantSchema;

  const {
    register,
    handleSubmit,
    setValue,
    watch,
    formState: { errors },
  } = useForm<CreateTenantInput | UpdateTenantInput>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      name: tenant?.name || "",
      slug: tenant?.slug || "",
      customDomain: tenant?.customDomain || "",
      planType: tenant?.planType || "basic",
      enabledModules: tenant?.enabledModules || [],
      primaryColor: tenant?.primaryColor || "#3B82F6",
      secondaryColor: tenant?.secondaryColor || "#10B981",
    },
  });

  const selectedPlan = watch("planType") as PlanType;
  const selectedModules = watch("enabledModules") || [];

  useEffect(() => {
    if (availableModules.length > 0) {
      setModules(availableModules);
    }
  }, [availableModules]);

  const handleNameChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const name = e.target.value;
    setValue("name", name);
    if (mode === "create") {
      setValue("slug", generateSlug(name), { shouldValidate: true });
    }
  };

  const onSubmit = async (data: CreateTenantInput | UpdateTenantInput) => {
    setIsSubmitting(true);
    setError(null);

    try {
      if (mode === "create") {
        await tenantService.createTenant(data as any);
        router.push("/super-admin/tenants");
      } else if (tenant) {
        await tenantService.updateTenant(tenant.id, data as any);
        router.push(`/super-admin/tenants/${tenant.id}`);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : "An error occurred");
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-8">
      {error && (
        <div className="rounded-md bg-destructive/10 p-4 text-sm text-destructive">
          {error}
        </div>
      )}

      <div className="grid gap-8 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle>Basic Information</CardTitle>
            <CardDescription>
              Enter the basic details for this tenant
            </CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="name">Tenant Name *</Label>
              <Input
                id="name"
                placeholder="Springfield Academy"
                {...register("name")}
                onChange={handleNameChange}
              />
              {errors.name && (
                <p className="text-sm text-destructive">{errors.name.message as string}</p>
              )}
            </div>

              {mode === "create" && (
                <>
                <div className="space-y-2">
                  <Label htmlFor="slug">Slug *</Label>
                  <Input
                    id="slug"
                    placeholder="springfield-academy"
                    {...register("slug")}
                  />
                  {"slug" in errors && (
                    <p className="text-sm text-destructive">{(errors as any).slug?.message as string}</p>
                  )}
                  <p className="text-xs text-muted-foreground">
                    This will be used in the URL: yourapp.com/{watch("slug") || "slug"}
                  </p>
                </div>
                </>
              )}

            <div className="space-y-2">
              <Label htmlFor="customDomain">Custom Domain</Label>
              <Input
                id="customDomain"
                placeholder="school.example.com"
                {...register("customDomain")}
              />
              {errors.customDomain && (
                <p className="text-sm text-destructive">{errors.customDomain.message as string}</p>
              )}
            </div>

            <div className="space-y-3">
              <Label>Plan Type *</Label>
              <RadioGroup
                value={selectedPlan}
                onValueChange={(value) => setValue("planType", value as PlanType)}
                className="flex flex-col gap-3"
              >
                {planOptions.map((plan) => (
                  <div key={plan.value} className="flex items-center space-x-2">
                    <RadioGroupItem value={plan.value} id={plan.value} />
                    <Label htmlFor={plan.value} className="font-normal cursor-pointer">
                      <span className="font-medium">{plan.label}</span>
                      <span className="text-muted-foreground"> - {plan.description}</span>
                    </Label>
                  </div>
                ))}
              </RadioGroup>
            </div>
          </CardContent>
        </Card>

        <div className="space-y-8">
          <Card>
            <CardHeader>
              <CardTitle>Branding</CardTitle>
              <CardDescription>
                Customize the tenant&apos;s brand colors
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <ColorPicker
                label="Primary Color"
                value={watch("primaryColor") || "#3B82F6"}
                onChange={(color) => setValue("primaryColor", color)}
              />
              <ColorPicker
                label="Secondary Color"
                value={watch("secondaryColor") || "#10B981"}
                onChange={(color) => setValue("secondaryColor", color)}
              />
            </CardContent>
          </Card>
        </div>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Modules</CardTitle>
          <CardDescription>
            Select the modules available for this tenant. Some modules require higher plan levels.
          </CardDescription>
        </CardHeader>
        <CardContent>
          {modulesLoading ? (
            <div className="flex items-center justify-center py-8">
              <Loader2 className="h-6 w-6 animate-spin text-muted-foreground" />
            </div>
          ) : (
            <ModuleSelector
              modules={modules}
              selectedModules={selectedModules}
              planType={selectedPlan || "basic"}
              onChange={(modules) => setValue("enabledModules", modules)}
            />
          )}
          {errors.enabledModules && (
            <p className="mt-4 text-sm text-destructive">{errors.enabledModules.message as string}</p>
          )}
        </CardContent>
      </Card>

      <div className="flex items-center justify-between">
        <Link href="/super-admin/tenants">
          <Button variant="outline" type="button">
            <ArrowLeft className="mr-2 h-4 w-4" />
            Cancel
          </Button>
        </Link>
        <Button type="submit" disabled={isSubmitting}>
          {isSubmitting && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
          {mode === "create" ? "Create Tenant" : "Save Changes"}
        </Button>
      </div>
    </form>
  );
}
