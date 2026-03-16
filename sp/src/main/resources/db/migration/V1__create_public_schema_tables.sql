-- V1__create_public_schema_tables.sql
-- Super Admin Module - Public Schema Tables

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
CREATE INDEX idx_tenants_custom_domain ON public.tenants(custom_domain);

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
CREATE INDEX idx_subscriptions_status ON public.subscriptions(status);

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
CREATE INDEX idx_audit_action ON public.audit_logs(action);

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

CREATE INDEX idx_super_admin_email ON public.super_admin_users(email);
CREATE INDEX idx_super_admin_role ON public.super_admin_users(role);

-- Seed data for modules
INSERT INTO public.modules (code, name, description, required_plan) VALUES
    ('attendance', 'Attendance Management', 'Track and manage student attendance records', 'basic'),
    ('grades', 'Grade Management', 'Manage student grades and academic performance', 'basic'),
    ('schedule', 'Class Scheduling', 'Create and manage class schedules', 'standard'),
    ('finance', 'Financial Management', 'Handle tuition fees, payments, and financial transactions', 'premium'),
    ('communication', 'Parent Communication', 'Send notifications and messages to parents', 'standard'),
    ('reports', 'Advanced Reporting', 'Generate comprehensive reports and analytics', 'premium');
