"use client";

import { useState, useCallback } from "react";
import Link from "next/link";
import { Plus, Search, Filter } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { TenantList } from "@/components/super-admin/TenantList";
import { useTenants } from "@/hooks/super-admin/useTenants";
import type { TenantStatus } from "@/types/super-admin/tenant";

export default function TenantsPage() {
  const [searchQuery, setSearchQuery] = useState("");
  
  const {
    tenants,
    isLoading,
    error,
    params,
    updateParams,
    refresh,
  } = useTenants({
    initialParams: { search: searchQuery },
  });

  const handleSearch = useCallback((query: string) => {
    setSearchQuery(query);
    updateParams({ search: query, page: 0 });
  }, [updateParams]);

  const handleStatusChange = async (id: string, status: TenantStatus) => {
    console.log(`Changing status of ${id} to ${status}`);
    refresh();
  };

  const handleDelete = async (id: string) => {
    console.log(`Deleting tenant ${id}`);
    refresh();
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Tenants</h1>
          <p className="text-muted-foreground">
            Manage your platform tenants
          </p>
        </div>
        <Link href="/super-admin/tenants/new">
          <Button>
            <Plus className="mr-2 h-4 w-4" />
            Create Tenant
          </Button>
        </Link>
      </div>

      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <CardTitle>All Tenants</CardTitle>
            <div className="flex items-center space-x-2">
              <div className="relative">
                <Search className="absolute left-2.5 top-2.5 h-4 w-4 text-muted-foreground" />
                <Input
                  placeholder="Search tenants..."
                  className="pl-9"
                  value={searchQuery}
                  onChange={(e) => handleSearch(e.target.value)}
                />
              </div>
              <Button variant="outline" size="icon">
                <Filter className="h-4 w-4" />
              </Button>
            </div>
          </div>
        </CardHeader>
        <CardContent>
          <TenantList
            tenants={tenants}
            isLoading={isLoading}
            searchValue={searchQuery}
            onSearch={handleSearch}
            onStatusChange={handleStatusChange}
            onDelete={handleDelete}
          />
        </CardContent>
      </Card>
    </div>
  );
}
