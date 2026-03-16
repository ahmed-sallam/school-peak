# Super Admin Module - Implementation Plan

**Document ID:** SA-IMPL-001  
**Created:** 2026-03-16  
**Status:** Ready for Implementation  
**Based on:** [super-admin-module-prd.md](../docs/super-admin-module-prd.md)

---

## Executive Summary

This document outlines the phased implementation plan for the Super Admin Module, a central management hub for the School Peak multi-tenant platform. The implementation spans6 phases over approximately 5.5 weeks.

---

## Phase 0: Foundation Setup (Week 1)

### Sprint 0.1: Backend Infrastructure

#### Tasks

- [ ] Add PostgreSQL, JPA, Flyway, Security dependencies to `pom.xml`
- [ ] Configure `application.yml` for multi-tenant database setup
- [ ] Create base package structure
- [ ] Set up Docker Compose for PostgreSQL + MinIO
- [ ] Create global exception handler (`@ControllerAdvice`)
- [ ] Add base entities: `BaseEntity` with UUID, audit fields

#### Package Structure

```
com.tech_peak.sp/
├── config/
├── entity/
├── repository/
├── service/
│   └── impl/
├── dto/
├── controller/
├── exception/
└── util/
```

#### Dependencies to Add

```xml
<!-- pom.xml additions -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-database-postgresql</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.6</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
<dependency>
    <groupId>io.minio</groupId>
    <artifactId>minio</artifactId>
    <version>8.5.13</version>
</dependency>
<dependency>
    <groupId>dev.samstevens.totp</groupId>
    <artifactId>totp</artifactId>
    <version>1.7.1</version>
</dependency>
```

#### Files to Create

| File | Purpose |
|------|---------|
| `docker-compose.yml` | PostgreSQL + MinIO containers |
| `application-dev.yml` | Development configuration |
| `application-prod.yml` | Production configuration |
| `config/DatabaseConfig.java` | Multi-tenant DataSource config |
| `entity/BaseEntity.java` | Base entity with audit fields |
| `exception/GlobalExceptionHandler.java` | Centralized exception handling |
| `exception/ApiException.java` | Custom API exception |
| `dto/ApiResponse.java` | Standard API response wrapper |

#### Deliverables

- [ ] Docker Compose configuration working
- [ ] Database connection established
- [ ] Base configuration classes created
- [ ] Application starts successfully with all dependencies

---

### Sprint 0.2: Database Schema Setup

#### Tasks

- [ ] Create Flyway migration: `V1__create_public_schema_tables.sql`
- [ ] Implement public schema tables
- [ ] Create database indexes for performance
- [ ] Seed default modules data

#### Database Tables

```sql
-- V1__create_public_schema_tables.sql

-- Extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- tenants table
CREATE TABLE public.tenants (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug                    VARCHAR(50) UNIQUE NOT NULL,
    custom_domain           VARCHAR(255) UNIQUE,
    schema_name             VARCHAR(63) UNIQUE NOT NULL,
    name                    VARCHAR(255) NOT NULL,
    status                  VARCHAR(20) NOT NULL DEFAULT 'trial',
    plan_type               VARCHAR(20) NOT NULL DEFAULT 'basic',
    logo_url                TEXT,
    favicon_url             TEXT,
    primary_color           VARCHAR(7) DEFAULT '#3B82F6',
    secondary_color         VARCHAR(7) DEFAULT '#10B981',
    enabled_modules         JSONB DEFAULT '[]'::jsonb,
    settings                JSONB DEFAULT '{}'::jsonb,
    created_at              TIMESTAMPTZ DEFAULT NOW(),
    updated_at              TIMESTAMPTZ DEFAULT NOW(),
    created_by              UUID,
    updated_by              UUID,
    deleted_at              TIMESTAMPTZ,
    is_deleted              BOOLEAN DEFAULT FALSE
);

CREATE INDEX idx_tenants_slug ON public.tenants(slug);
CREATE INDEX idx_tenants_status ON public.tenants(status);
CREATE INDEX idx_tenants_schema ON public.tenants(schema_name);

-- modules table
CREATE TABLE public.modules (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code                    VARCHAR(50) UNIQUE NOT NULL,
    name                    VARCHAR(255) NOT NULL,
    description             TEXT,
    is_active               BOOLEAN DEFAULT TRUE,
    required_plan           VARCHAR(20) DEFAULT 'basic',
    created_at              TIMESTAMPTZ DEFAULT NOW()
);

-- subscriptions table
CREATE TABLE public.subscriptions (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id               UUID NOT NULL REFERENCES public.tenants(id),
    plan_type               VARCHAR(20) NOT NULL,
    status                  VARCHAR(20) NOT NULL,
    start_date              DATE NOT NULL,
    end_date                DATE,
    trial_ends_at           TIMESTAMPTZ,
    billing_cycle           VARCHAR(20) DEFAULT 'monthly',
    amount                  DECIMAL(10, 2),
    currency                VARCHAR(3) DEFAULT 'USD',
    created_at              TIMESTAMPTZ DEFAULT NOW(),
    updated_at              TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_subscriptions_tenant ON public.subscriptions(tenant_id);

-- audit_logs table
CREATE TABLE public.audit_logs (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id               UUID REFERENCES public.tenants(id),
    user_id                 UUID NOT NULL,
    action                  VARCHAR(50) NOT NULL,
    entity_type             VARCHAR(50) NOT NULL,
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

-- super_admin_users table
CREATE TABLE public.super_admin_users (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email                   VARCHAR(255) UNIQUE NOT NULL,
    full_name               VARCHAR(255) NOT NULL,
    password_hash           VARCHAR(255),
    role                    VARCHAR(20) DEFAULT 'admin',
    is_active               BOOLEAN DEFAULT TRUE,
    last_login              TIMESTAMPTZ,
    mfa_enabled             BOOLEAN DEFAULT FALSE,
    mfa_secret              VARCHAR(255),
    created_at              TIMESTAMPTZ DEFAULT NOW(),
    updated_at              TIMESTAMPTZ DEFAULT NOW()
);

-- Seed data for modules
INSERT INTO public.modules (code, name, required_plan) VALUES
    ('attendance', 'Attendance Management', 'basic'),
    ('grades', 'Grade Management', 'basic'),
    ('schedule', 'Class Scheduling', 'standard'),
    ('finance', 'Financial Management', 'premium'),
    ('communication', 'Parent Communication', 'standard'),
    ('reports', 'Advanced Reporting', 'premium');
```

#### Deliverables

- [ ] Flyway migrations execute successfully
- [ ] All tables created in public schema
- [ ] Seed data inserted for modules

---

### Sprint 0.3: Security & Auth Foundation

#### Tasks

- [ ] Add Spring Security + JWT dependencies
- [ ] Implement JWT token provider
- [ ] Create `SuperAdminUser` entity and repository
- [ ] Implement OTP-based authentication flow
- [ ] Add MFA support (TOTP)
- [ ] Create role-based authorization (`@PreAuthorize`)

#### Files to Create

| File | Purpose |
|------|---------|
| `entity/SuperAdminUser.java` | Super admin user entity |
| `repository/SuperAdminUserRepository.java` | User repository |
| `security/JwtTokenProvider.java` | JWT token generation/validation |
| `security/OtpService.java` | OTP generation and validation |
| `security/MfaService.java` | TOTP/MFA handling |
| `security/SecurityConfig.java` | Security filter chain config |
| `security/JwtAuthenticationFilter.java` | JWT filter |
| `service/AuthService.java` | Authentication service |
| `service/impl/AuthServiceImpl.java` | Auth implementation |
| `controller/AuthController.java` | Auth endpoints |
| `dto/LoginRequest.java` | Login request DTO |
| `dto/OtpVerifyRequest.java` | OTP verification DTO |
| `dto/AuthResponse.java` | Auth response DTO |

#### API Endpoints

```
POST /api/v1/super-admin/auth/login
POST /api/v1/super-admin/auth/verify-otp
POST /api/v1/super-admin/auth/refresh-token
POST /api/v1/super-admin/auth/logout
```

#### Deliverables

- [ ] JWT authentication working
- [ ] OTP generation and validation
- [ ] MFA/TOTP support implemented
- [ ] Role-based access control configured

---

## Phase 1: Core Backend - Tenant CRUD (Week 2)

### Sprint 1.1: Tenant Entity & Services

#### Tasks

- [ ] Create `Tenant` entity with all fields from PRD
- [ ] Create `TenantRepository` with custom queries
- [ ] Create DTOs for tenant operations
- [ ] Implement `TenantService` interface and implementation
- [ ] Implement schema provisioning service
- [ ] Add slug/domain uniqueness validation

#### Files to Create

| File | Purpose |
|------|---------|
| `entity/Tenant.java` | Tenant entity |
| `entity/Module.java` | Module entity |
| `entity/Subscription.java` | Subscription entity |
| `repository/TenantRepository.java` | Tenant repository |
| `repository/ModuleRepository.java` | Module repository |
| `repository/SubscriptionRepository.java` | Subscription repository |
| `dto/CreateTenantRequest.java` | Create tenant request |
| `dto/UpdateTenantRequest.java` | Update tenant request |
| `dto/TenantResponse.java` | Tenant response |
| `dto/TenantListResponse.java` | Paginated tenant list |
| `dto/StatusChangeRequest.java` | Status change request |
| `service/TenantService.java` | Tenant service interface |
| `service/impl/TenantServiceImpl.java` | Tenant service impl |
| `service/SchemaProvisioningService.java` | Schema creation |

#### Tenant Entity

```java
@Entity
@Table(name = "tenants", schema = "public")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tenant extends BaseEntity {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @Column(updatable = false, nullable = false)
    private UUID id;
    
    @Column(unique = true, nullable = false, length = 50)
    private String slug;
    
    @Column(unique = true)
    private String customDomain;
    
    @Column(unique = true, nullable = false, length = 63)
    private String schemaName;
    
    @Column(nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TenantStatus status = TenantStatus.TRIAL;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlanType planType = PlanType.BASIC;
    
    private String logoUrl;
    private String faviconUrl;
    private String primaryColor = "#3B82F6";
    private String secondaryColor = "#10B981";
    
    @Column(columnDefinition = "jsonb")
    private List<String> enabledModules = new ArrayList<>();
    
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> settings = new HashMap<>();
    
    @Column(name = "is_deleted")
    private Boolean deleted = false;
    
    private Instant deletedAt;
}
```

#### Schema Provisioning Service

```java
@Service
@RequiredArgsConstructor
public class SchemaProvisioningService {
    
    private final EntityManager entityManager;
    
    @Transactional
    public void createTenantSchema(String schemaName) {
        String createSchema = "CREATE SCHEMA IF NOT EXISTS " + schemaName;
        entityManager.createNativeQuery(createSchema).executeUpdate();
        
        // Run tenant schema migrations
        createTenantTables(schemaName);
    }
    
    private void createTenantTables(String schemaName) {
        // Create base tenant tables (users, students, etc.)
        // This can be extended with Flyway per-tenant migrations
    }
    
    @Transactional
    public void dropTenantSchema(String schemaName) {
        String dropSchema = "DROP SCHEMA IF EXISTS " + schemaName + " CASCADE";
        entityManager.createNativeQuery(dropSchema).executeUpdate();
    }
}
```

#### Deliverables

- [ ] Tenant entity with all fields
- [ ] Repository with custom queries
- [ ] DTOs created
- [ ] Service layer implemented
- [ ] Schema provisioning working

---

### Sprint 1.2: Tenant Controller & APIs

#### Tasks

- [ ] Create `TenantController` with full CRUD endpoints
- [ ] Implement pagination and filtering
- [ ] Add request validation (Bean Validation)
- [ ] Create Swagger/OpenAPI documentation
- [ ] Add rate limiting annotations

#### Files to Create

| File | Purpose |
|------|---------|
| `controller/TenantController.java` | Tenant REST controller |
| `dto/TenantFilterRequest.java` | Filter/pagination params |
| `dto/ApiResponse.java` | Standard API response |
| `config/OpenApiConfig.java` | Swagger configuration |

#### Controller Endpoints

```java
@RestController
@RequestMapping("/api/v1/super-admin/tenants")
@RequiredArgsConstructor
@Tag(name = "Tenant Management", description = "Super Admin tenant operations")
public class TenantController {
    
    private final TenantService tenantService;
    
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<TenantResponse> createTenant(@Valid @RequestBody CreateTenantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tenantService.createTenant(request));
    }
    
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<PaginatedResponse<TenantResponse>> listTenants(TenantFilterRequest filter) {
        return ResponseEntity.ok(tenantService.listTenants(filter));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<TenantResponse> getTenant(@PathVariable UUID id) {
        return ResponseEntity.ok(tenantService.getTenantById(id));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<TenantResponse> updateTenant(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTenantRequest request) {
        return ResponseEntity.ok(tenantService.updateTenant(id, request));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteTenant(@PathVariable UUID id) {
        tenantService.deleteTenant(id);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<TenantResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusChangeRequest request) {
        return ResponseEntity.ok(tenantService.updateStatus(id, request));
    }
}
```

#### Deliverables

- [ ] All CRUD endpoints working
- [ ] Pagination and filtering implemented
- [ ] Validation working
- [ ] Swagger documentation available

---

### Sprint 1.3: Module & Subscription Services

#### Tasks

- [ ] Create `ModuleService` for module management
- [ ] Create `SubscriptionService` for subscription lifecycle
- [ ] Implement plan-based module restrictions
- [ ] Add subscription history tracking

#### Files to Create

| File | Purpose |
|------|---------|
| `service/ModuleService.java` | Module service interface |
| `service/impl/ModuleServiceImpl.java` | Module service impl |
| `controller/ModuleController.java` | Module endpoints |
| `service/SubscriptionService.java` | Subscription service interface |
| `service/impl/SubscriptionServiceImpl.java` | Subscription service impl |
| `controller/SubscriptionController.java` | Subscription endpoints |

#### Endpoints

```
GET    /api/v1/super-admin/modules
PUT    /api/v1/super-admin/tenants/{id}/modules
GET    /api/v1/super-admin/tenants/{id}/subscription
PUT    /api/v1/super-admin/tenants/{id}/subscription
```

#### Deliverables

- [ ] Module listing and filtering
- [ ] Module enable/disable for tenants
- [ ] Subscription management
- [ ] Plan-based restrictions working

---

## Phase 2: Frontend Dashboard (Week 3)

### Sprint 2.1: Frontend Infrastructure Setup

#### Tasks

- [ ] Install frontend dependencies
- [ ] Set up API client (ky or axios)
- [ ] Create authentication context/hooks
- [ ] Create base layout components
- [ ] Configure i18n (Arabic RTL + English)
- [ ] Set up dark/light theme toggle

#### Dependencies to Add

```bash
npm install \
  axios \
  framer-motion \
  zod \
  react-hook-form \
  @hookform/resolvers \
  next-intl \
  recharts \
  date-fns \
  sonner \
  lucide-react

# Shadcn UI components
npx shadcn@latest add button
npx shadcn@latest add input
npx shadcn@latest add card
npx shadcn@latest add table
npx shadcn@latest add dialog
npx shadcn@latest add dropdown-menu
npx shadcn@latest add select
npx shadcn@latest add toast
npx shadcn@latest add badge
npx shadcn@latest add skeleton
```

#### Files to Create

| File | Purpose |
|------|---------|
| `lib/api-client.ts` | Axios/ky instance with interceptors |
| `contexts/AuthContext.tsx` | Auth state management |
| `hooks/useAuth.ts` | Auth hook |
| `components/shared/admin/AdminSidebar.tsx` | Navigation sidebar |
| `components/shared/admin/AdminHeader.tsx` | Header with user menu |
| `components/shared/admin/AdminAuthGuard.tsx` | Route protection |
| `app/(admin)/super-admin/layout.tsx` | Admin layout wrapper |
| `middleware.ts` | Route protection middleware |

#### API Client Setup

```typescript
// lib/api-client.ts
import axios from 'axios';

const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true,
});

apiClient.interceptors.request.use((config) => {
  const token = getCookie('auth_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Redirect to login
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default apiClient;
```

#### Deliverables

- [ ] All dependencies installed
- [ ] API client configured
- [ ] Auth context working
- [ ] Layout components created
- [ ] Theme toggle working

---

### Sprint 2.2: Authentication Pages

#### Tasks

- [ ] Create login page with OTP flow
- [ ] Create MFA verification page
- [ ] Implement protected route guard
- [ ] Add session management (HTTPOnly cookies)

#### Files to Create

| File | Purpose |
|------|---------|
| `app/(auth)/login/page.tsx` | Login page |
| `app/(auth)/verify-otp/page.tsx` | OTP verification |
| `app/(auth)/layout.tsx` | Auth layout |
| `components/auth/LoginForm.tsx` | Login form component |
| `components/auth/OtpForm.tsx` | OTP input component |
| `services/authService.ts` | Auth API calls |

#### Login Flow

```
1. User enters email
2. System sends OTP to email
3. User enters OTP
4. If MFA enabled, show MFA screen
5. On success, set HTTPOnly cookie
6. Redirect to dashboard
```

#### Deliverables

- [ ] Login page with OTP
- [ ] MFA verification working
- [ ] Protected routes implemented
- [ ] Session management complete

---

### Sprint 2.3: Tenant List& Dashboard

#### Tasks

- [ ] Create Dashboard overview page with stats
- [ ] Create Tenant list page with data table
- [ ] Implement search, filter, pagination
- [ ] Add status badges and quick actions

#### Files to Create

| File | Purpose |
|------|---------|
| `app/(admin)/super-admin/page.tsx` | Dashboard overview |
| `app/(admin)/super-admin/tenants/page.tsx` | Tenant list |
| `components/super-admin/TenantList.tsx` | Tenant table component |
| `components/super-admin/TenantCard.tsx` | Tenant card for grid view |
| `components/super-admin/StatusBadge.tsx` | Status indicator |
| `components/super-admin/DashboardStats.tsx` | Stats cards |
| `components/super-admin/StatisticsChart.tsx` | Charts |
| `hooks/super-admin/useTenants.ts` | Tenant data hook |
| `hooks/super-admin/useDashboardStats.ts` | Dashboard stats hook |
| `services/super-admin/tenantService.ts` | Tenant API calls |
| `services/super-admin/statisticsService.ts` | Statistics API calls |
| `types/super-admin/tenant.ts` | Tenant types |
| `types/super-admin/statistics.ts` | Stats types |

#### Types

```typescript
// types/super-admin/tenant.ts
export type TenantStatus = 'active' | 'suspended' | 'trial';
export type PlanType = 'basic' | 'standard' | 'premium';

export interface Tenant {
  id: string;
  slug: string;
  customDomain?: string;
  schemaName: string;
  name: string;
  status: TenantStatus;
  planType: PlanType;
  logoUrl?: string;
  faviconUrl?: string;
  primaryColor: string;
  secondaryColor: string;
  enabledModules: string[];
  createdAt: string;
  updatedAt: string;
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}
```

#### Deliverables

- [ ] Dashboard with stats
- [ ] Tenant list with pagination
- [ ] Search andfilter working
- [ ] Status badges showing correctly

---

## Phase 3: Advanced Features (Week 4)

### Sprint 3.1: Tenant Creation & Edit Forms

#### Tasks

- [ ] Create tenant creation form with validation
- [ ] Implement slug auto-generation from name
- [ ] Add real-time domain/slug validation
- [ ] Create tenant edit page
- [ ] Add module selector with plan restrictions

#### Files to Create

| File | Purpose |
|------|---------|
| `app/(admin)/super-admin/tenants/new/page.tsx` | Create tenant page |
| `app/(admin)/super-admin/tenants/[id]/edit/page.tsx` | Edit tenant page |
| `app/(admin)/super-admin/tenants/[id]/page.tsx` | Tenant details page |
| `components/super-admin/TenantForm.tsx` | Tenant form component |
| `components/super-admin/ModuleSelector.tsx` | Module selection |
| `components/ui/color-picker.tsx` | Color picker input |
| `lib/validations/tenant.ts` | Zod schemas |

#### Form Validation

```typescript
// lib/validations/tenant.ts
import { z } from 'zod';

export const createTenantSchema = z.object({
  name: z.string().min(2).max(255),
  slug: z.string().min(2).max(50).regex(/^[a-z0-9-]+$/),
  customDomain: z.string().optional(),
  planType: z.enum(['basic', 'standard', 'premium']),
  enabledModules: z.array(z.string()),
});

export type CreateTenantInput = z.infer<typeof createTenantSchema>;
```

#### Deliverables

- [ ] Create tenant form working
- [ ] Edit tenant form working
- [ ] Slug validation working
- [ ] Module selector with restrictions

---

### Sprint 3.2: Branding Management

#### Tasks

- [ ] Implement file upload endpoint (MinIO/S3 integration)
- [ ] Create branding editor component
- [ ] Add color picker for primary/secondary colors
- [ ] Implement logo/favicon upload with preview
- [ ] Add live branded portal preview

#### Backend Files

| File | Purpose |
|------|---------|
| `config/MinioConfig.java` | MinIO configuration |
| `service/FileStorageService.java` | File storage service |
| `service/impl/MinioStorageServiceImpl.java` | MinIO implementation |
| `controller/BrandingController.java` | Branding endpoints |
| `dto/BrandingUploadResponse.java` | Upload response |

#### Frontend Files

| File | Purpose |
|------|---------|
| `components/super-admin/BrandingEditor.tsx` | Branding form |
| `components/super-admin/ColorPicker.tsx` | Color input |
| `components/ui/file-upload.tsx` | File upload component |
| `app/(admin)/super-admin/tenants/[id]/branding/page.tsx` | Branding page |

#### Endpoints

```
POST   /api/v1/super-admin/tenants/{id}/branding/logo
POST   /api/v1/super-admin/tenants/{id}/branding/favicon
PUT    /api/v1/super-admin/tenants/{id}/branding/colors
```

#### Deliverables

- [ ] Logo upload working
- [ ] Favicon upload working
- [ ] Color picker functional
- [ ] MinIO integration complete

---

### Sprint 3.3: Statistics & Reporting

#### Tasks

- [ ] Create statistics aggregation service
- [ ] Implement per-tenant statistics endpoint
- [ ] Add dashboard overview API
- [ ] Create charts using Recharts
- [ ] Implement CSV export

#### Backend Files

| File | Purpose |
|------|---------|
| `service/StatisticsService.java` | Statistics aggregation |
| `service/impl/StatisticsServiceImpl.java` | Implementation |
| `controller/StatisticsController.java` | Stats endpoints |
| `dto/DashboardStatsResponse.java` | Dashboard stats |
| `dto/TenantStatisticsResponse.java` | Per-tenant stats |

#### Frontend Files

| File | Purpose |
|------|---------|
| `components/super-admin/DashboardStats.tsx` | Stats cards |
| `components/super-admin/TenantsByPlanChart.tsx` | Pie chart |
| `components/super-admin/TenantGrowthChart.tsx` | Line chart |
| `hooks/super-admin/useStatistics.ts` | Stats hook |

#### Endpoints

```
GET    /api/v1/super-admin/dashboard/overview
GET    /api/v1/super-admin/tenants/{id}/statistics
GET    /api/v1/super-admin/reports/export?format=csv
```

#### Deliverables

- [ ] Statistics service working
- [ ] Dashboard data displayed
- [ ] Charts rendering correctly
- [ ] CSV export functional

---

## Phase 4: Security & Audit (Week 5)

### Sprint 4.1: Audit Logging

#### Tasks

- [ ] Create `AuditLog` entity and repository
- [ ] Implement AOP-based audit logging aspect
- [ ] Log all CREATE, UPDATE, DELETE, STATUS_CHANGE actions
- [ ] Store old/new values as JSONB
- [ ] Create audit log viewing API

#### Files to Create

| File | Purpose |
|------|---------|
| `entity/AuditLog.java` | Audit log entity |
| `repository/AuditLogRepository.java` | Repository |
| `aspect/AuditLogAspect.java` | AOP aspect |
| `service/AuditService.java` | Audit service |
| `service/impl/AuditServiceImpl.java` | Implementation |
| `annotation/Auditable.java` | Custom annotation |
| `controller/AuditController.java` | Audit endpoints |

#### AOP Aspect

```java
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {
    
    private final AuditService auditService;
    
    @AfterReturning(
        pointcut = "@annotation(auditable)",
        returning = "result"
    )
    public void logAction(JoinPoint joinPoint, Auditable auditable, Object result) {
        // Extract action details
        // Save audit log
    }
}
```

#### Deliverables

- [ ] Audit logging working
- [ ] All actions logged
- [ ] Audit API endpoints

---

### Sprint 4.2: Security Hardening

#### Tasks

- [ ] Add rate limiting filter
- [ ] Implement request validation sanitization
- [ ] Add CORS configuration for frontend
- [ ] Implement tenant context security filter
- [ ] Add virus scanning for file uploads
- [ ] Security headers configuration

#### Files to Create

| File | Purpose |
|------|---------|
| `config/RateLimitConfig.java` | Rate limit config |
| `filter/RateLimitFilter.java` | Rate limit filter |
| `filter/TenantContextFilter.java` | Tenant context |
| `config/CorsConfig.java` | CORS configuration |
| `config/SecurityHeadersConfig.java` | Security headers |

#### Rate Limiting

```java
@Configuration
public class RateLimitConfig {
    
    // Read operations: 100 req/min
    // Write operations: 20 req/min
    // File uploads: 10 req/min
}
```

#### Deliverables

- [ ] Rate limiting working
- [ ] CORS configured
- [ ] Tenant context filter
- [ ] Security headers set

---

### Sprint 4.3: Testing

#### Tasks

- [ ] Unit tests for all services
- [ ] Integration tests for all controllers
- [ ] Test schema provisioning
- [ ] Test authentication flow
- [ ] Test multi-tenant data isolation

#### Test Files

| File | Purpose |
|------|---------|
| `TenantServiceTest.java` | Service unit tests |
| `TenantControllerIntegrationTest.java` | Controller integration |
| `SchemaProvisioningServiceTest.java` | Schema creation tests |
| `AuthServiceTest.java` | Auth tests |

#### Test Commands

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=TenantServiceTest

# Run with verbose output
mvn test -Dtest=TenantServiceTest -X
```

#### Deliverables

- [ ]80%+ code coverage
- [ ] All tests passing
- [ ] Integration tests working

---

## Phase 5: Deployment & Documentation (Week 6)

### Sprint 5.1: Documentation

#### Tasks

- [ ] API documentation (Swagger/OpenAPI)
- [ ] Database schema documentation
- [ ] Deployment guide
- [ ] User manual for Super Admins
- [ ] Update README.md

#### Files to Create

| File | Purpose |
|------|---------|
| `docs/api-documentation.md` | API docs |
| `docs/database-schema.md` | DB schema |
| `docs/deployment-guide.md` | Deployment steps |
| `docs/super-admin-user-guide.md` | User manual |
| `README.md` | Project README |

#### Deliverables

- [ ] All documentation complete
- [ ] Swagger UI accessible
- [ ] README updated

---

### Sprint 5.2: Deployment

#### Tasks

- [ ] Create production Docker Compose
- [ ] Set up environment configurations
- [ ] Database migration scripts for production
- [ ] Load testing
- [ ] Security audit review
- [ ] Production deployment

#### Files to Create

| File | Purpose |
|------|---------|
| `docker-compose.prod.yml` | Production compose |
| `.env.production` | Prod environment |
| `nginx.conf` | Reverse proxy |
| `scripts/deploy.sh` | Deployment script |

#### Deliverables

- [ ] Production environment ready
- [ ] Deployment successful
- [ ] Monitoring configured

---

## Summary Timeline

| Phase | Duration | Key Deliverables |
|-------|----------|------------------|
| 0: Foundation | 1 week | DB setup, Auth, Base structure |
| 1: Core Backend | 1 week | Tenant CRUD APIs, Schema provisioning |
| 2: Frontend Dashboard | 1 week | Auth pages, Tenant list, Dashboard |
| 3: Advanced Features | 1 week | Forms, Branding, Statistics |
| 4: Security & Audit | 1 week | Audit logs, Security hardening, Tests |
| 5: Deployment | 0.5 week | Documentation, Production deploy |

**Total Duration:** 5.5 weeks

---

## Risk Mitigation

| Risk | Mitigation |
|------|------------|
| Schema provisioning timeout | Implement async provisioning with job queue |
| Large tenant list performance | Implement pagination and caching |
| Cross-tenant data leakage | Thorough security testing, code review |
| File upload vulnerabilities | Virus scanning, size limits, type validation |

---

## Dependencies

| Dependency | Owner | Status |
|------------|-------|--------|
| PostgreSQL with schema support | DevOps | Available |
| MinIO/S3 for file storage | DevOps | Required |
| Email service for OTP | Backend | Required |
| JWT authentication | Backend | Required |

---

## Success Criteria

- [ ] All P0 requirements implemented
- [ ] 80%+ test coverage
- [ ] All API endpoints documented
- [ ] Frontend responsive and accessible
- [ ] Security audit passed
- [ ] Performance benchmarks met (500ms response time)
- [ ] Production deployment successful

---

## Document History

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0.0 | 2026-03-16 | AI Agent | Initial implementation plan |