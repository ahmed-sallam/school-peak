import { TenantForm } from "@/components/super-admin/TenantForm";

export default function CreateTenantPage() {
  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold tracking-tight">Create Tenant</h1>
        <p className="text-muted-foreground">
          Add a new tenant to your platform
        </p>
      </div>
      <TenantForm mode="create" />
    </div>
  );
}
