# School Peak - Database Schema Documentation

**Document ID:** SA-DB-001  
**Version:** 1.0  
**Last Updated:** 2026-03-17

---

## 1. Overview

This document describes the database schema for the School Peak multi-tenant platform. The Super Admin module operates in the `public` schema, which stores tenant metadata, modules, subscriptions, and audit logs.

---

## 2. Database Architecture

### 2.1 Multi-Tenant Strategy

```
┌─────────────────────────────────────────────────────────────┐
│                    PostgreSQL Database                       │
├─────────────────────────────────────────────────────────────┤
│  public schema (metadata & platform data)                    │
│  ├── tenants, modules, subscriptions, audit_logs,            │
│  │   super_admin_users                                       │
│  └── Flyway migrations                                       │
├─────────────────────────────────────────────────────────────┤
│  tenant_{slug} schema (per-tenant data)                     │
│  ├── users, students, classes, assignments, etc.             │
│  └── Created automatically on tenant provisioning           │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 Technology Stack

| Component | Technology |
|-----------|------------|
| Database | PostgreSQL 16+ |
| ORM | Spring Data JPA / Hibernate |
| Migrations | Flyway |
| Connection Pooling | HikariCP |

---

## 3. Public Schema Tables

### 3.1 tenants

The central table storing all tenant (school) information.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PK, DEFAULT gen_random_uuid() | Unique identifier |
| `slug` | VARCHAR(50) | UNIQUE, NOT NULL | URL-friendly identifier (subdomain) |
| `custom_domain` | VARCHAR(255) | UNIQUE | Optional custom domain |
| `schema_name` | VARCHAR(63) | UNIQUE, NOT NULL | PostgreSQL schema name |
| `name` | VARCHAR(255) | NOT NULL | Display name |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'trial' | active, suspended, trial |
| `plan_type` | VARCHAR(20) | NOT NULL, DEFAULT 'basic' | basic, standard, premium |
| `logo_url` | TEXT | NULLABLE | Tenant logo URL |
| `favicon_url` | TEXT | NULLABLE | Tenant favicon URL |
| `primary_color` | VARCHAR(7) | DEFAULT '#3B82F6' | Primary brand color |
| `secondary_color` | VARCHAR(7) | DEFAULT '#10B981' | Secondary brand color |
| `enabled_modules` | JSONB | DEFAULT '[]' | Enabled module codes |
| `settings` | JSONB | DEFAULT '{}' | Extensible configuration |
| `created_at` | TIMESTAMPTZ | DEFAULT NOW() | Creation timestamp |
| `updated_at` | TIMESTAMPTZ | DEFAULT NOW() | Last update timestamp |
| `created_by` | UUID | NULLABLE | Creator user ID |
| `updated_by` | UUID | NULLABLE | Last updater user ID |
| `deleted_at` | TIMESTAMPTZ | NULLABLE | Soft delete timestamp |
| `is_deleted` | BOOLEAN | DEFAULT FALSE | Soft delete flag |

#### Indexes

```sql
CREATE INDEX idx_tenants_slug ON public.tenants(slug);
CREATE INDEX idx_tenants_status ON public.tenants(status);
CREATE INDEX idx_tenants_schema ON public.tenants(schema_name);
CREATE INDEX idx_tenants_custom_domain ON public.tenants(custom_domain);
```

---

### 3.2 modules

System modules that can be enabled per tenant based on subscription plan.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PK, DEFAULT gen_random_uuid() | Unique identifier |
| `code` | VARCHAR(50) | UNIQUE, NOT NULL | Module code (e.g., 'attendance') |
| `name` | VARCHAR(255) | NOT NULL | Display name |
| `description` | TEXT | NULLABLE | Module description |
| `is_active` | BOOLEAN | DEFAULT TRUE | Active status |
| `required_plan` | VARCHAR(20) | DEFAULT 'basic' | Minimum plan required |
| `created_at` | TIMESTAMPTZ | DEFAULT NOW() | Creation timestamp |

#### Seed Data

| Code | Name | Required Plan |
|------|------|---------------|
| attendance | Attendance Management | basic |
| grades | Grade Management | basic |
| schedule | Class Scheduling | standard |
| finance | Financial Management | premium |
| communication | Parent Communication | standard |
| reports | Advanced Reporting | premium |

---

### 3.3 subscriptions

Subscription lifecycle management for each tenant.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PK, DEFAULT gen_random_uuid() | Unique identifier |
| `tenant_id` | UUID | FK → tenants(id), NOT NULL | Tenant reference |
| `plan_type` | VARCHAR(20) | NOT NULL | Plan being subscribed |
| `status` | VARCHAR(20) | NOT NULL | active, canceled, expired |
| `start_date` | DATE | NOT NULL | Subscription start |
| `end_date` | DATE | NULLABLE | Subscription end |
| `trial_ends_at` | TIMESTAMPTZ | NULLABLE | Trial expiration |
| `billing_cycle` | VARCHAR(20) | DEFAULT 'monthly' | monthly, yearly |
| `amount` | DECIMAL(10,2) | NULLABLE | Subscription price |
| `currency` | VARCHAR(3) | DEFAULT 'USD' | Currency code |
| `created_at` | TIMESTAMPTZ | DEFAULT NOW() | Creation timestamp |
| `updated_at` | TIMESTAMPTZ | DEFAULT NOW() | Last update timestamp |

#### Indexes

```sql
CREATE INDEX idx_subscriptions_tenant ON public.subscriptions(tenant_id);
CREATE INDEX idx_subscriptions_status ON public.subscriptions(status);
```

---

### 3.4 audit_logs

Comprehensive audit trail for all administrative actions.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PK, DEFAULT gen_random_uuid() | Unique identifier |
| `tenant_id` | UUID | FK → tenants(id), NULLABLE | Tenant reference |
| `user_id` | UUID | NOT NULL | User who performed action |
| `action` | VARCHAR(50) | NOT NULL | Action type (CREATE, UPDATE, DELETE) |
| `entity_type` | VARCHAR(50) | NOT NULL | Entity type (tenant, subscription) |
| `entity_id` | UUID | NULLABLE | Affected entity ID |
| `old_values` | JSONB | NULLABLE | Previous values |
| `new_values` | JSONB | NULLABLE | New values |
| `ip_address` | INET | NULLABLE | Client IP address |
| `user_agent` | TEXT | NULLABLE | Client user agent |
| `created_at` | TIMESTAMPTZ | DEFAULT NOW() | Action timestamp |

#### Indexes

```sql
CREATE INDEX idx_audit_tenant ON public.audit_logs(tenant_id);
CREATE INDEX idx_audit_user ON public.audit_logs(user_id);
CREATE INDEX idx_audit_created ON public.audit_logs(created_at);
CREATE INDEX idx_audit_action ON public.audit_logs(action);
```

---

### 3.5 super_admin_users

Platform administrators with access to Super Admin module.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PK, DEFAULT gen_random_uuid() | Unique identifier |
| `email` | VARCHAR(255) | UNIQUE, NOT NULL | Admin email |
| `full_name` | VARCHAR(255) | NOT NULL | Full name |
| `password_hash` | VARCHAR(255) | NULLABLE | Password hash (nullable for OTP) |
| `role` | VARCHAR(20) | DEFAULT 'admin' | super_admin, admin, viewer |
| `is_active` | BOOLEAN | DEFAULT TRUE | Account active status |
| `last_login` | TIMESTAMPTZ | NULLABLE | Last login timestamp |
| `mfa_enabled` | BOOLEAN | DEFAULT FALSE | MFA enabled flag |
| `mfa_secret` | VARCHAR(255) | NULLABLE | TOTP secret |
| `created_at` | TIMESTAMPTZ | DEFAULT NOW() | Creation timestamp |
| `updated_at` | TIMESTAMPTZ | DEFAULT NOW() | Last update timestamp |

#### Indexes

```sql
CREATE INDEX idx_super_admin_email ON public.super_admin_users(email);
CREATE INDEX idx_super_admin_role ON public.super_admin_users(role);
```

---

## 4. Tenant Schema Structure

When a new tenant is created, a new PostgreSQL schema is automatically provisioned with the following base tables:

```
tenant_{schema_name}
├── users
│   ├── id (UUID, PK)
│   ├── email (VARCHAR)
│   ├── password_hash (VARCHAR)
│   ├── role (VARCHAR)
│   ├── first_name (VARCHAR)
│   ├── last_name (VARCHAR)
│   ├── is_active (BOOLEAN)
│   ├── created_at (TIMESTAMPTZ)
│   └── updated_at (TIMESTAMPTZ)
├── students
│   ├── id (UUID, PK)
│   ├── student_id (VARCHAR)
│   ├── first_name (VARCHAR)
│   ├── last_name (VARCHAR)
│   ├── date_of_birth (DATE)
│   ├── gender (VARCHAR)
│   ├── enrollment_date (DATE)
│   ├── status (VARCHAR)
│   └── created_at (TIMESTAMPTZ)
├── classes
│   ├── id (UUID, PK)
│   ├── name (VARCHAR)
│   ├── grade_level (VARCHAR)
│   ├── academic_year (VARCHAR)
│   ├── created_at (TIMESTAMPTZ)
│   └── updated_at (TIMESTAMPTZ)
├── subjects
│   ├── id (UUID, PK)
│   ├── name (VARCHAR)
│   ├── code (VARCHAR)
│   ├── description (TEXT)
│   └── created_at (TIMESTAMPTZ)
├── enrollments
│   ├── id (UUID, PK)
│   ├── student_id (UUID, FK)
│   ├── class_id (UUID, FK)
│   ├── academic_year (VARCHAR)
│   ├── status (VARCHAR)
│   └── enrolled_at (TIMESTAMPTZ)
└── academic_records
    ├── id (UUID, PK)
    ├── student_id (UUID, FK)
    ├── subject_id (UUID, FK)
    ├── academic_year (VARCHAR)
    ├── term (VARCHAR)
    ├── grade (VARCHAR)
    ├── score (DECIMAL)
    ├── teacher_id (UUID, FK)
    └── created_at (TIMESTAMPTZ)
```

---

## 5. Entity Relationships

```
┌─────────────────────┐       ┌─────────────────────┐
│  super_admin_users  │       │      tenants        │
│                     │       │                     │
│  - id (PK)          │       │  - id (PK)          │
│  - email            │       │  - slug             │
│  - role             │       │  - schema_name     │
└─────────┬───────────┘       │  - status           │
          │                  │  - plan_type        │
          │ creates/         └──────────┬───────────┘
          │ edits                      │
          │                   ┌─────────┴───────────┐
          │                   │                     │
          ▼                   ▼                     ▼
┌─────────────────┐   ┌───────────────┐   ┌───────────────┐
│   audit_logs    │   │  subscriptions │   │    modules    │
│                 │   │               │   │               │
│  - tenant_id(FK)│◄──│  - tenant_id  │   │  - code       │
│  - user_id (FK) │   │  - plan_type  │   │  - name       │
│  - action       │   │  - status     │   │  - required_  │
│  - entity_type  │   │  - start_date │   │    plan       │
└─────────────────┘   └───────────────┘   └───────────────┘
```

---

## 6. Security & Data Isolation

### 6.1 Schema Isolation

Each tenant's data is isolated in its own PostgreSQL schema:
- Schema name: `tenant_{slug}` (max 63 chars per PostgreSQL limit)
- Access controlled via application-level tenant context
- No cross-schema queries in normal operations

### 6.2 Tenant Context Flow

```
Request → X-Tenant-ID Header → TenantContext → Schema Router → Target Schema
```

### 6.3 Data Protection

| Measure | Implementation |
|---------|----------------|
| Row-Level Security | Application-controlled via tenant context |
| Audit Logging | All CRUD operations logged to public.audit_logs |
| Encrypted Storage | Sensitive fields encrypted at rest |
| SQL Injection Prevention | Parameterized queries, input sanitization |

---

## 7. Migrations

### 7.1 Migration History

| Version | Description |
|---------|-------------|
| V1 | Create public schema tables (tenants, modules, subscriptions, audit_logs, super_admin_users) |

### 7.2 Running Migrations

```bash
# Development
mvn flyway:migrate

# Production
mvn flyway:migrate -Dflyway.configFiles=application-prod.yml
```

---

## 8. Performance Considerations

### 8.1 Indexing Strategy

- All foreign keys are indexed
- Frequently queried columns (status, slug, email) have dedicated indexes
- JSONB columns indexed for specific query patterns

### 8.2 Query Optimization

- Use pagination for list endpoints (default: 20 items)
- Implement caching for read-heavy operations
- Connection pooling via HikariCP (default: 10 connections)

---

## 9. Backup & Recovery

### 9.1 Backup Strategy

| Type | Frequency | Retention |
|------|-----------|-----------|
| Full Database | Daily | 30 days |
| WAL Archiving | Continuous | 7 days |
| Table-specific | Weekly | 90 days |

### 9.2 Recovery Procedures

```bash
# Restore from full backup
pg_restore -d school_peak -c backup.dump

# Point-in-time recovery
pg_restore -d school_peak --target-time="2026-03-15 10:00:00" backup.dump
```

---

## 10. Appendix

### 10.1 PostgreSQL Version Requirements

- Minimum: PostgreSQL 16.0
- Recommended: PostgreSQL 16.2+

### 10.2 Required Extensions

```sql
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
```

### 10.3 Table Sizes (Estimated)

| Table | Estimated Rows | Storage |
|-------|---------------|---------|
| tenants | 1 - 10,000 | < 10 MB |
| modules | 6 (fixed) | < 1 KB |
| subscriptions | 1 - 10,000 | < 10 MB |
| audit_logs | 100,000 - 10,000,000 | 100 MB - 10 GB |
| super_admin_users | 1 - 100 | < 1 MB |

---

**Document Version:** 1.0  
**Last Updated:** 2026-03-17  
**Maintained By:** School Peak Development Team
