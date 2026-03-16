# Super Admin Module - Product Requirements Document (PRD)

**Document ID:** SA-PRD-001  
**Created:** 2026-03-16  
**Status:** Draft  
**Author:** Product Team  
**Last Updated:** 2026-03-16

---

## 1. Feature Overview

The Super Admin Module is the central management hub for the School Peak multi-tenant platform. It enables platform administrators to create, configure, monitor, and manage tenant schools (schools using the School Peak SaaS). This module operates in the **public schema** and handles tenant provisioning, subscription management, branding configuration, and system-wide analytics.

---

## 2. Problem Statement

### PainPoints Addressed

1. **No Central Tenant Management**: Currently, there is no way to onboard new schools, configure their branding, or manage their subscription lifecycle.

2. **Manual Schema Provisioning**: Database schema creation for new tenants requires manual intervention, causing delays and potential errors.

3. **Lack of Visibility**: Platform administrators cannot monitor tenant usage, subscription status, or system health centrally.

4. **Inconsistent Branding**: Each tenant needs to customize their portal (colors, logos, fonts) but lacks a self-service configuration panel.

5. **Module Control**: Schools on different subscription tiers should have access to different feature sets, requiring a module toggle mechanism.

---

## 3. Goals

| Goal ID | Goal Statement | Success Metric |
|---------|----------------|----------------|
| G1 | Enable rapid tenant provisioning with automatic schema creation | New tenant onboarding completed in <5 minutes |
| G2 | Provide centralized tenant management dashboard | Admin can view/manage all tenants from single interface |
| G3 | Support subscription lifecycle management | 100% of tenant status changes reflected within 30 seconds |
| G4 | Enable per-tenant branding configuration | Each tenant can have unique branding applied system-wide |

---

## 4. User Stories

### US-1: Create New Tenant
> **As a** Super Admin,  
> **I want to** create a new tenant school with automatic schema provisioning,  
> **So that** schools can quickly onboard to the platform without manual database setup.

**Acceptance Criteria:**
- Admin can access tenant creation form
- System validates unique subdomain/slug
- Schema is automatically created in PostgreSQL
- Default configuration is applied
- Admin receives confirmation with tenant access details

### US-2: Manage Tenant Configuration
> **As a** Super Admin,  
> **I want to** update tenant branding, enabled modules, and plan type,  
> **So that** each school's portal reflects their brand and subscription tier.

**Acceptance Criteria:**
- Admin can edit tenant name, colors, logo, favicon
- Admin can enable/disable specific modules per tenant
- Changes are reflected immediately after saving
- Historical configurations are logged for audit

### US-3: Manage Tenant Status
> **As a** Super Admin,  
> **I want to** activate, suspend, or puttenants on trial status,  
> **So that** subscription lifecycle is properly managed and non-paying tenants can be restricted.

**Acceptance Criteria:**
- Admin can change tenant status (Active/Suspended/Trial)
- Suspended tenants cannot access their portal
- Status change is logged with timestamp and reason
- Affected tenant users receive notification

### US-4: View Tenant Statistics
> **As a** Super Admin,  
> **I want to** view usage statistics and system metrics for each tenant,  
> **So that** I can monitor platform health and identify high-usage tenants.

**Acceptance Criteria:**
- Dashboard displays tenant list with key metrics
- Metrics include: user count, storage used, API calls, last login
- Admin can filter/sort tenants by various criteria
- Export functionality available for reporting

---

## 5. Functional Requirements

### FR-1: Tenant Management
| ID | Requirement | Priority |
|----|-------------|----------|
| FR-1.1 | Create new tenant with auto schema provisioning | P0 |
| FR-1.2 | Edit tenant configuration (name, domain, branding) | P0 |
| FR-1.3 | DeleteTenant (soft delete with data archival) | P1 |
| FR-1.4 | List all tenants with pagination and filtering | P0 |
| FR-1.5 | Search tenants by name, domain, or status | P1 |

### FR-2: Subscription Management
| ID | Requirement | Priority |
|----|-------------|----------|
| FR-2.1 | Assign/modify plan type (Basic, Standard, Premium) | P0 |
| FR-2.2 | Change tenant status (Active, Suspended, Trial) | P0 |
| FR-2.3 | Set trial expiration date | P1 |
| FR-2.4 | Track subscription history | P1 |

### FR-3: Branding Configuration
| ID | Requirement | Priority |
|----|-------------|----------|
| FR-3.1 | Upload and store tenant logo (PNG/JPG/SVG) | P0 |
| FR-3.2 | Upload and store tenant favicon | P1 |
| FR-3.3 | Configure primary and secondary brand colors | P0 |
| FR-3.4 | Set tenant display name and custom domain | P0 |

### FR-4: Module Management
| ID | Requirement | Priority |
|----|-------------|----------|
| FR-4.1 | Define available modules in system | P0 |
| FR-4.2 | Enable/disable modules per tenant | P0 |
| FR-4.3 | Module changes reflected without restart | P1 |

### FR-5: Analytics & Reporting
| ID | Requirement | Priority |
|----|-------------|----------|
| FR-5.1 | Dashboard with tenant overview | P0 |
| FR-5.2 | Per-tenant usage statistics | P1 |
| FR-5.3 | System-wide metrics aggregation | P2 |
| FR-5.4 | Export reports (CSV/PDF) | P2 |

---

## 6. Non-Functional Requirements

### NFR-1: Performance
- Tenant list API response time: <500ms for 1000 tenants
- Schema provisioning: <30 seconds
- Dashboard load time: <2 seconds

### NFR-2: Security
- Super Admin access requires MFA
- All API endpoints protected with JWT + role-based access
- Audit logging for all administrative actions
- Encrypted storage for sensitive tenant data

### NFR-3: Scalability
- Support for 10,000+ tenants
- Horizontal scaling capability for tenant routing
- Database connection pooling per-tenant

### NFR-4: Availability
- 99.9% uptime SLA for Super Admin module
- Graceful degradation if individual tenant schema unavailable

### NFR-5: Data Isolation
- Complete data isolation between tenant schemas
- No cross-tenant data leakage
- Secure schema boundaries with role-based access

---

## 7. Technical Specifications

### 7.1 Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    Frontend (Next.js 16)                     │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐ │
│  │ Dashboard   │  │ Tenant CRUD │  │ Analytics/Reports    │ │
│  └─────────────┘  └─────────────┘  └─────────────────────┘ │
└────────────────────────────┬────────────────────────────────┘
                             │ HTTP/REST
┌────────────────────────────▼────────────────────────────────┐
│                 Backend (Spring Boot 4.x)                    │
│  ┌─────────────────────────────────────────────────────────┐│
│  │              Public Schema (super_admin)                ││
│  │  ┌───────────┐  ┌───────────┐  ┌───────────────────────┐││
│  │  │ Tenant    │  │ User      │  │ Subscription/Module   │││
│  │  │ Service   │  │ Service   │  │ Services              │││
│  │  └───────────┘  └───────────┘  └───────────────────────┘││
│  └─────────────────────────────────────────────────────────┘│
│                           │                                  │
│  ┌───────────────────────▼─────────────────────────────────┐│
│  │              PostgreSQL Database                        ││
│  │  ┌─────────────┐ ┌─────────────┐ ┌──────────────────┐  ││
│  │  │ public      │ │ tenant_1    │ │ tenant_N         │  ││
│  │  │ (metadata) │ │ (data)      │ │ (data)           │  ││
│  │  └─────────────┘ └─────────────┘ └──────────────────┘  ││
│  └─────────────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────────────┘
```

### 7.2 Multi-Tenant Routing

```java
// Tenant Resolution Flow
Request → X-Tenant-ID Header → TenantContext → Schema Router → Target Schema
```

**Tenant Resolution Strategy:**
1. Extract tenant identifier from request header (`X-Tenant-ID`)
2. Resolve to schema name via `public.tenants` table
3. Set schema context for current request
4. Execute queries against tenant schema
5. Clear context after request completion

### 7.3 Technology Stack

| Layer | Technology | Purpose |
|-------|------------|---------|
| Backend Language | Java 21+ | Core application logic |
| Framework | Spring Boot 4.x | REST APIs, Security, DI |
| Database | PostgreSQL 16 | Multi-tenant data storage |
| ORM | Spring Data JPA / Hibernate | Database operations |
| Migrations | Flyway | Schema versioning |
| Authentication | JWT + MFA | Super Admin security |
| File Storage | MinIO / S3 | Logo/favicon storage |
| Frontend | Next.js 16 + React 19 | Admin dashboard UI |
| UI Components | Shadcn UI + Tailwind CSS | Component library |

---

## 8. Database Schema Design

### 8.1 Public Schema Tables

All Super Admin data resides in the `public` schema.

#### Table: `tenants`

```sql
CREATE TABLE public.tenants (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug                    VARCHAR(50) UNIQUE NOT NULL,  -- Subdomain identifier
    custom_domain           VARCHAR(255) UNIQUE,           -- Optional custom domain
    schema_name             VARCHAR(63) UNIQUE NOT NULL, -- PostgreSQL schema name
    name                    VARCHAR(255) NOT NULL,
    status                  VARCHAR(20) NOT NULL DEFAULT 'trial', -- active, suspended, trial
    plan_type               VARCHAR(20) NOT NULL DEFAULT 'basic', -- basic, standard, premium
    
    -- Branding
    logo_url                TEXT,
    favicon_url             TEXT,
    primary_color           VARCHAR(7) DEFAULT '#3B82F6',
    secondary_color         VARCHAR(7) DEFAULT '#10B981',
    
    -- Configuration
    enabled_modules         JSONB DEFAULT '[]'::jsonb,    -- ["module1", "module2"]
    settings                JSONB DEFAULT '{}'::jsonb,    -- Extensible config
    
    -- Audit
    created_at              TIMESTAMPTZ DEFAULT NOW(),
    updated_at              TIMESTAMPTZ DEFAULT NOW(),
    created_by              UUID,
    updated_by              UUID,
    
    -- Soft delete
    deleted_at              TIMESTAMPTZ,
    is_deleted              BOOLEAN DEFAULT FALSE
);

-- Indexes
CREATE INDEX idx_tenants_slug ON public.tenants(slug);
CREATE INDEX idx_tenants_status ON public.tenants(status);
CREATE INDEX idx_tenants_schema ON public.tenants(schema_name);
```

#### Table: `modules`

```sql
CREATE TABLE public.modules (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code                    VARCHAR(50) UNIQUE NOT NULL,   -- "attendance", "grades", etc.
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    is_active               BOOLEAN DEFAULT TRUE,
    required_plan           VARCHAR(20) DEFAULT 'basic',  -- Minimum plan required
    created_at              TIMESTAMPTZ DEFAULT NOW()
);

-- Seed Data
INSERT INTO public.modules (code, name, required_plan) VALUES
    ('attendance', 'Attendance Management', 'basic'),
    ('grades', 'Grade Management', 'basic'),
    ('schedule', 'Class Scheduling', 'standard'),
    ('finance', 'Financial Management', 'premium'),
    ('communication', 'Parent Communication', 'standard'),
    ('reports', 'Advanced Reporting', 'premium');
```

#### Table: `subscriptions`

```sql
CREATE TABLE public.subscriptions (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id               UUID NOT NULL REFERENCES public.tenants(id),
    plan_type               VARCHAR(20) NOT NULL,
    status                  VARCHAR(20) NOT NULL,           -- active, canceled, expired
    start_date              DATE NOT NULL,
    end_date                DATE,
    trial_ends_at           TIMESTAMPTZ,
    billing_cycle           VARCHAR(20) DEFAULT 'monthly', -- monthly, yearly
    amount                  DECIMAL(10, 2),
    currency                VARCHAR(3) DEFAULT 'USD',
    created_at              TIMESTAMPTZ DEFAULT NOW(),
    updated_at              TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_subscriptions_tenant ON public.subscriptions(tenant_id);
```

#### Table: `audit_logs`

```sql
CREATE TABLE public.audit_logs (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id               UUID REFERENCES public.tenants(id),
    user_id                 UUID NOT NULL,
    action                  VARCHAR(50) NOT NULL,          -- CREATE, UPDATE, DELETE, STATUS_CHANGE
    entity_type             VARCHAR(50) NOT NULL,          -- tenant, subscription, etc.
    entity_id               UUID,
    old_values              JSONB,
    new_values              JSONB,
    ip_address              INET,
    user_agent              TEXT,
    created_at              TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_audit_tenant ON public.audit_logs(tenant_id);
CREATE INDEX idx_audit_user ON public.audit_logs(user_id);
CREATE INDEX idx_audit_created ON public.audit_logs(created_at);
```

#### Table: `super_admin_users`

```sql
CREATE TABLE public.super_admin_users (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email                   VARCHAR(255) UNIQUE NOT NULL,
    full_name               VARCHAR(255) NOT NULL,
    password_hash           VARCHAR(255),                   -- Optional (OTP-based auth)
    role                    VARCHAR(20) DEFAULT 'admin',    -- super_admin, admin, viewer
    is_active               BOOLEAN DEFAULT TRUE,
    last_login              TIMESTAMPTZ,
    mfa_enabled             BOOLEAN DEFAULT FALSE,
    mfa_secret              VARCHAR(255),
    created_at              TIMESTAMPTZ DEFAULT NOW(),
    updated_at              TIMESTAMPTZ DEFAULT NOW()
);
```

### 8.2 Entity Relationships

```
┌─────────────────┐       ┌─────────────────┐
│  super_admin_   │       │    tenants      │
│     users       │       │                 │
│                 │       │  - id (PK)      │
│  - id (PK)      │       │  - slug         │
│  - email        │       │  - schema_name  │
│  - role         │       │  - status       │
└────────┬────────┘       │  - plan_type    │
         │                └────────┬────────┘
         │                         │
         │ creates/edits            │ has many
         ▼                         ▼
┌─────────────────┐       ┌─────────────────┐
│   audit_logs    │       │  subscriptions  │
│                 │       │                 │
│  - tenant_id(FK)│◄──────│  - tenant_id(FK)│
│  - user_id (FK) │       │  - plan_type    │
│  - action       │       │  - start_date   │
└─────────────────┘       └─────────────────┘
```

---

## 9. API Endpoints

### Base Path: `/api/v1/super-admin/`

### Authentication Header
```
Authorization: Bearer <JWT_TOKEN>
X-Admin-Role: super_admin
```

### 9.1 Tenant Management

#### `POST /api/v1/super-admin/tenants`
Create a new tenant with automatic schema provisioning.

**Request Body:**
```json
{
  "name": "Springfield Academy",
  "slug": "springfield-academy",
  "customDomain": "springfield.schoolpeak.com",
  "planType": "standard",
  "enabledModules": ["attendance", "grades", "schedule"]
}
```

**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Springfield Academy",
  "slug": "springfield-academy",
  "schemaName": "tenant_springfield_academy",
  "status": "trial",
  "planType": "standard",
  "createdAt": "2026-03-16T10:00:00Z"
}
```

#### `GET /api/v1/super-admin/tenants`
List all tenants with pagination and filtering.

**Query Parameters:**
| Parameter | Type | Description |
|-----------|------|-------------|
| `page` | int | Page number (default: 0) |
| `size` | int | Page size (default: 20) |
| `status` | string | Filter by status |
| `plan` | string | Filter by plan type |
| `search` | string | Search by name or slug |
| `sortBy` | string | Sort field |
| `sortOrder` | string | asc /desc |

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "name": "Springfield Academy",
      "slug": "springfield-academy",
      "status": "active",
      "planType": "premium",
      "enabledModules": ["attendance", "grades", "schedule", "finance"],
      "createdAt": "2026-03-16T10:00:00Z"
    }
  ],
  "totalElements": 150,
  "totalPages": 8,
  "size": 20,
  "number": 0
}
```

#### `GET /api/v1/super-admin/tenants/{id}`
Get tenant details by ID.

#### `PUT /api/v1/super-admin/tenants/{id}`
Update tenant configuration.

**Request Body:**
```json
{
  "name": "Springfield Academy Updated",
  "primaryColor": "#FF5733",
  "secondaryColor": "#33FF57",
  "enabledModules": ["attendance", "grades", "schedule", "finance", "reports"]
}
```

#### `DELETE /api/v1/super-admin/tenants/{id}`
Soft delete a tenant (sets `is_deleted = true`).

#### `PATCH /api/v1/super-admin/tenants/{id}/status`
Update tenant status.

**Request Body:**
```json
{
  "status": "suspended",
  "reason": "Payment overdue - 30 days"
}
```

### 9.2 Branding Management

#### `POST /api/v1/super-admin/tenants/{id}/branding/logo`
Upload tenant logo.

**Request:** `multipart/form-data`
- `file`: Image file (PNG/JPG/SVG, max5MB)

**Response (200 OK):**
```json
{
  "logoUrl": "https://storage.schoolpeak.com/tenants/550e8400.../logo.png"
}
```

#### `PUT /api/v1/super-admin/tenants/{id}/branding/colors`
Update tenant brand colors.

**Request Body:**
```json
{
  "primaryColor": "#3B82F6",
  "secondaryColor": "#10B981"
}
```

### 9.3 Module Management

#### `GET /api/v1/super-admin/modules`
List all available system modules.

**Response (200 OK):**
```json
[
  {
    "id": "550e8400-...",
    "code": "attendance",
    "name": "Attendance Management",
    "requiredPlan": "basic",
    "isActive": true
  }
]
```

#### `PUT /api/v1/super-admin/tenants/{id}/modules`
Update enabled modules for a tenant.

**Request Body:**
```json
{
  "enabledModules": ["attendance", "grades", "schedule", "finance"]
}
```

### 9.4 Subscription Management

#### `GET /api/v1/super-admin/tenants/{id}/subscription`
Get tenant subscription details.

#### `PUT /api/v1/super-admin/tenants/{id}/subscription`
Update tenant subscription.

**Request Body:**
```json
{
  "planType": "premium",
  "billingCycle": "yearly",
  "startDate": "2026-04-01"
}
```

### 9.5 Analytics & Statistics

#### `GET /api/v1/super-admin/dashboard/overview`
Get system-wide overview statistics.

**Response (200 OK):**
```json
{
  "totalTenants": 150,
  "activeTenants": 120,
  "trialTenants": 25,
  "suspendedTenants": 5,
  "newTenantsThisMonth": 12,
  "tenantsByPlan": [
    {"plan": "basic", "count": 50},
    {"plan": "standard", "count": 70},
    {"plan": "premium", "count": 30}
  ]
}
```

#### `GET /api/v1/super-admin/tenants/{id}/statistics`
Get per-tenant usage statistics.

**Response (200 OK):**
```json
{
  "tenantId": "550e8400-...",
  "userCount": 1250,
  "studentCount": 1000,
  "staffCount": 250,
  "storageUsed": "45.2 GB",
  "apiCallsThisMonth": 125000,
  "lastActivity": "2026-03-16T09:45:00Z"
}
```

### 9.6 Authentication Endpoints

#### `POST /api/v1/super-admin/auth/login`
Super Admin authentication (OTP-based).

#### `POST /api/v1/super-admin/auth/verify-otp`
Verify OTP and obtain JWT token.

---

## 10. Frontend Components

### Directory Structure

```
sp_nextjs/
├── app/
│   └── (admin)/
│       └── super-admin/
│           ├── layout.tsx          # Super Admin layout with auth
│           ├── page.tsx            # Dashboard overview
│           ├── tenants/
│           │   ├── page.tsx        # Tenant list
│           │   ├── [id]/
│           │   │   ├── page.tsx    # Tenant details
│           │   │   ├── edit/
│           │   │   │   └── page.tsx # Edit tenant
│           │   │   └──statistics/
│           │   │       └── page.tsx # Tenant stats
│           │   └── new/
│           │       └── page.tsx    # Create new tenant
│           └── settings/
│               └── page.tsx        # Super Admin settings
├── components/
│   ├── shared/
│   │   └── admin/
│   │       ├── AdminSidebar.tsx
│   │       ├── AdminHeader.tsx
│   │       └── AdminAuthGuard.tsx
│   └── super-admin/
│       ├── TenantList.tsx
│       ├── TenantForm.tsx
│       ├── TenantCard.tsx
│       ├── BrandingEditor.tsx
│       ├── ModuleSelector.tsx
│       ├── SubscriptionManager.tsx
│       ├── StatusBadge.tsx
│       └── StatisticsChart.tsx
├── hooks/
│   └── super-admin/
│       ├── useTenants.ts
│       ├── useTenant.ts
│       ├── useModules.ts
│       └── useDashboardStats.ts
├── services/
│   └── super-admin/
│       ├── tenantService.ts
│       ├── moduleService.ts
│       ├── subscriptionService.ts
│       └── statisticsService.ts
└── types/
    └── super-admin/
        ├── tenant.ts
        ├── module.ts
        ├── subscription.ts
        └── statistics.ts
```

### Key Components

#### `TenantList.tsx`
```typescript
interface TenantListProps {
  tenants: PaginatedResponse<Tenant>;
  onEdit: (id: string) => void;
  onStatusChange: (id: string, status: TenantStatus) => void;
  onDelete: (id: string) => void;
}

// Features:
// - Paginated table view
// - Search and filter controls
// - Status indicators with color coding
// - Quick action buttons (edit, suspend, delete)
// - Bulk operations support
```

#### `TenantForm.tsx`
```typescript
interface TenantFormProps {
  tenant?: Tenant; // undefined for create mode
  onSubmit: (data: CreateTenantRequest | UpdateTenantRequest) => void;
  onCancel: () => void;
}

// Features:
// - Form validation with Zod
// - Slug auto-generation from name
// - Domain validation
// - Module selection with plan restrictions
// - Real-time validation feedback
```

#### `BrandingEditor.tsx`
```typescript
interface BrandingEditorProps {
  tenantId: string;
  currentBranding: BrandingConfig;
  onSave: (config: BrandingConfig) => void;
}

// Features:
// - Logo/favicon upload with preview
// - Color picker for primary/secondary colors
// - Live preview of branded portal
// - Reset to defaults option
```

#### `ModuleSelector.tsx`
```typescript
interface ModuleSelectorProps {
  availableModules: Module[];
  selectedModules: string[];
  planType: PlanType;
  onChange: (modules: string[]) => void;
}

// Features:
// - Module cards with descriptions
// - Plan-based restrictions (disabled modules for lower tiers)
// - Bulk select/deselect
// - Module dependency handling
```

### UI/UX Guidelines

1. **RTL Support**: Full Arabic (RTL) support with language toggle
2. **Theme**: Dark/Light mode using Tailwind CSS `dark:` prefix
3. **Brand Colors**: Use tenant's primary/secondary colors where applicable
4. **Animations**: Subtle Framer Motion transitions for state changes
5. **Feedback**: Toast notifications for all CRUD operations
6. **Loading States**: Skeleton loaders for data fetching

---

## 11. Security Considerations

### 11.1 Authentication & Authorization

| Layer | Security Measure |
|-------|-------------------|
| Authentication | JWT tokens with 15-minute expiry |
| MFA | Time-based OTP (TOTP) mandatory for Super Admins |
| Session | HTTPOnly + Secure cookies only |
| Password | OTP-based (no passwords stored) |

### 11.2 API Security

| Endpoint | Security |
|----------|----------|
| All Super Admin endpoints | Role-based access (`SUPER_ADMIN` role) |
| Tenant creation | Audit log entry required |
| Status changes | Additional confirmation step |
| File uploads | Virus scanning, size limits (5MB) |

### 11.3 Data Isolation

```java
// TenantContext Security Pattern
@Component
public class TenantFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) {
        String tenantId = request.getHeader("X-Tenant-ID");
        
        if (tenantId != null) {
            // Validate tenant exists and is active
            Tenant tenant = tenantService.validateTenant(tenantId);
            
            if (tenant.getStatus() == Status.SUSPENDED) {
                response.sendError(403, "Tenant suspended");
                return;
            }
            
            // Set schema context
            TenantContext.setCurrentTenant(tenant);
        }
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            // Always clear context
            TenantContext.clear();
        }
    }
}
```

### 11.4 Audit Logging

All administrative actions are logged with:
- User ID
- Action type
- Entity affected
- Old and new values (JSONB)
- IP address
- User agent
- Timestamp

### 11.5 Rate Limiting

| Endpoint Category | Rate Limit |
|-------------------|------------|
| Read operations | 100 req/min |
| Write operations | 20 req/min |
| File uploads | 10 req/min |

---

## 12. Acceptance Criteria

### AC-1: Tenant Creation
- [ ] Super Admin can access tenant creation form
- [ ] Form validates all required fields (name, slug, plan)
- [ ] Slug uniqueness is validated in real-time
- [ ] Schema is automatically created in PostgreSQL
- [ ] Default configuration is applied
- [ ] Welcome email is sent to tenant admin
- [ ] Audit log entry is created
- [ ] Response time < 30 seconds for full provisioning

### AC-2: Tenant Configuration Update
- [ ] Admin can edit all tenant fields
- [ ] Logo upload supports PNG/JPG/SVG up to5MB
- [ ] Color picker provides live preview
- [ ] Invalid domains are rejected with clear error message
- [ ] Changes are persisted immediately
- [ ] Audit log captures before/after values

### AC-3: Tenant Status Management
- [ ] Status can be changed (Active ↔ Suspended ↔ Trial)
- [ ] Suspended tenants receive 403 Forbidden on all requests
- [ ] Status change requires reason input
- [ ] Affected tenant users receive email notification
- [ ] Changes reflected in dashboard within30 seconds

### AC-4: Module Management
- [ ] Module list displays all available modules
- [ ] Modules are grouped by minimum plan requirement
- [ ] Enabling/disabling modules updates tenant immediately
- [ ] Plan-incompatible modules are visually disabled
- [ ] Module changes don't require application restart

### AC-5: Dashboard & Analytics
- [ ] Dashboard loads within 2 seconds
- [ ] All statistics are accurate as of last 5 minutes
- [ ] Pagination works correctly for 10,000+ tenants
- [ ] Export generates valid CSV/PDF
- [ ] Charts are interactive and responsive

### AC-6: Security
- [ ] All endpoints return401 for unauthenticated requests
- [ ] Non-super-admin users receive403 Forbidden
- [ ] MFA is enforced for all Super Admin accounts
- [ ] JWT tokens expire after 15 minutes
- [ ] All sensitive actions are audit logged
- [ ] No tenant data leakage in error messages

---

## 13. Open Questions

| ID | Question | Status | Decision |
|----|----------|--------|----------|
| OQ-1 | Should Super Admin support multiple roles (super_admin, admin, viewer) or just one? | Open | [TBD] |
| OQ-2 | What is the trial period duration? | Open | [TBD - suggest 14 days] |
| OQ-3 | Should tenant deletion be permanent or soft-delete only? | Open | [TBD - suggest soft delete with 30-day retention] |
| OQ-4 | How should we handle schema migrations for existing tenants when adding new fields? | Open | [TBD - suggest Flyway per-tenant migration scripts] |
| OQ-5 | Should there be a limit on file storage per tenant based on plan? | Open | [TBD - suggest storage quotas] |
| OQ-6 | Need integration with external payment provider for subscriptions? | Open | [TBD - Stripe integration recommended] |

---

## 14. Dependencies & Risks

### Dependencies

| Dependency | Status | Owner |
|------------|--------|-------|
| PostgreSQL with schema support | Available | Platform |
| File storage (MinIO/S3) | Required | DevOps |
| Email service for notifications | Required | Backend |
| JWT authentication system | Required | Auth Team |
| Flyway migrations | Available | Backend |

### Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Schema provisioning timeout | High | Medium | Implement async provisioning with job queue |
| Large tenant list performance | Medium | Medium | Implement pagination and caching |
| Custom domain DNS propagation | Medium | Low | Document setup guide, provide status check |
| Cross-tenant data leakage | Critical | Low | Thorough security testing, code review |

---

## 15. Timeline Estimate

| Phase | Duration | Milestones |
|-------|----------|------------|
| Phase 1: Core Backend | 2 weeks | Schema provisioning, tenant CRUD APIs |
| Phase 2: Frontend Dashboard | 1.5 weeks | Tenant list, creation form, basic branding |
| Phase 3: Advanced Features | 1.5 weeks | Module management, statistics, audit logs |
| Phase 4: Testing & Security | 1 week | Integration tests, security audit, MFA |
| Phase 5: Deployment | 0.5 weeks | Production deployment, documentation |

**Total Estimated Duration:** 6.5 weeks

---

## 16. Document History

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0.0 | 2026-03-16 | Product Team | Initial PRD creation |

---

**Document Status:** Ready for Review  
**Next Step:** Technical review by Architecture Team  
**Review Deadline:** [TBD]