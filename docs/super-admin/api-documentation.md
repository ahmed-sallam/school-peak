# School Peak - Super Admin API Documentation

**Document ID:** SA-API-001  
**Version:** 1.0  
**Last Updated:** 2026-03-17

---

## 1. Overview

This document provides comprehensive API documentation for the School Peak Super Admin Module. All APIs follow RESTful principles and return JSON responses.

### 1.1 Base URL

```
Production: https://api.schoolpeak.com/api/v1/super-admin
Development: http://localhost:8080/api/v1/super-admin
```

### 1.2 Authentication

All endpoints require JWT authentication unless otherwise specified.

```
Authorization: Bearer <JWT_TOKEN>
```

### 1.3 Response Format

All responses follow this structure:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... }
}
```

### 1.4 Error Responses

```json
{
  "success": false,
  "message": "Error description",
  "errors": []
}
```

---

## 2. Authentication Endpoints

### 2.1 Request OTP

Send OTP to user's email for authentication.

**Endpoint:** `POST /auth/login`

**Request:**

```json
{
  "email": "admin@schoolpeak.com"
}
```

**Response (200):**

```json
{
  "success": true,
  "message": "OTP sent to your email",
  "data": "OTP sent"
}
```

---

### 2.2 Verify OTP

Verify OTP and obtain JWT tokens.

**Endpoint:** `POST /auth/verify-otp`

**Request:**

```json
{
  "email": "admin@schoolpeak.com",
  "otp": "123456"
}
```

**Response (200):**

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
    "expiresIn": 900,
    "user": {
      "id": "uuid",
      "email": "admin@schoolpeak.com",
      "fullName": "Admin User",
      "role": "SUPER_ADMIN"
    }
  }
}
```

---

### 2.3 Refresh Token

Refresh access token using refresh token.

**Endpoint:** `POST /auth/refresh-token`

**Request:**

```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIs..."
}
```

**Response (200):**

```json
{
  "success": true,
  "message": "Token refreshed",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
    "expiresIn": 900
  }
}
```

---

### 2.4 Logout

Logout user and clear session.

**Endpoint:** `POST /auth/logout`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Response (200):**

```json
{
  "success": true,
  "message": "Logged out successfully",
  "data": "Logged out"
}
```

---

## 3. Tenant Management Endpoints

### 3.1 Create Tenant

Create a new tenant with automatic schema provisioning.

**Endpoint:** `POST /tenants`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Request:**

```json
{
  "name": "Springfield Academy",
  "slug": "springfield-academy",
  "customDomain": "springfield.schoolpeak.com",
  "planType": "standard",
  "enabledModules": ["attendance", "grades", "schedule"]
}
```

**Response (201):**

```json
{
  "success": true,
  "message": "Tenant created successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Springfield Academy",
    "slug": "springfield-academy",
    "customDomain": "springfield.schoolpeak.com",
    "schemaName": "tenant_springfield_academy",
    "status": "trial",
    "planType": "standard",
    "logoUrl": null,
    "faviconUrl": null,
    "primaryColor": "#3B82F6",
    "secondaryColor": "#10B981",
    "enabledModules": ["attendance", "grades", "schedule"],
    "createdAt": "2026-03-17T10:00:00Z",
    "updatedAt": "2026-03-17T10:00:00Z"
  }
}
```

---

### 3.2 List Tenants

Get all tenants with pagination and filtering.

**Endpoint:** `GET /tenants`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| page | int | No | Page number (default: 0) |
| size | int | No | Page size (default: 20) |
| status | string | No | Filter by status (active, suspended, trial) |
| plan | string | No | Filter by plan type (basic, standard, premium) |
| search | string | No | Search by name or slug |
| sortBy | string | No | Sort field (createdAt, name, status) |
| sortOrder | string | No | Sort direction (asc, desc) |

**Response (200):**

```json
{
  "success": true,
  "message": "Tenants retrieved successfully",
  "data": {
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
}
```

---

### 3.3 Get Tenant

Get tenant by ID.

**Endpoint:** `GET /tenants/{id}`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Response (200):**

```json
{
  "success": true,
  "message": "Tenant retrieved successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Springfield Academy",
    "slug": "springfield-academy",
    "customDomain": "springfield.schoolpeak.com",
    "schemaName": "tenant_springfield_academy",
    "status": "active",
    "planType": "premium",
    "logoUrl": "https://storage.schoolpeak.com/tenants/550e8400/logo.png",
    "faviconUrl": "https://storage.schoolpeak.com/tenants/550e8400/favicon.ico",
    "primaryColor": "#3B82F6",
    "secondaryColor": "#10B981",
    "enabledModules": ["attendance", "grades", "schedule", "finance"],
    "createdAt": "2026-03-16T10:00:00Z",
    "updatedAt": "2026-03-16T10:00:00Z"
  }
}
```

---

### 3.4 Update Tenant

Update tenant configuration.

**Endpoint:** `PUT /tenants/{id}`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Request:**

```json
{
  "name": "Springfield Academy Updated",
  "primaryColor": "#FF5733",
  "secondaryColor": "#33FF57",
  "enabledModules": ["attendance", "grades", "schedule", "finance", "reports"]
}
```

**Response (200):**

```json
{
  "success": true,
  "message": "Tenant updated successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Springfield Academy Updated",
    "primaryColor": "#FF5733",
    "secondaryColor": "#33FF57",
    "enabledModules": ["attendance", "grades", "schedule", "finance", "reports"]
  }
}
```

---

### 3.5 Delete Tenant

Soft delete a tenant.

**Endpoint:** `DELETE /tenants/{id}`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Response (200):**

```json
{
  "success": true,
  "message": "Tenant deleted successfully",
  "data": null
}
```

---

### 3.6 Update Tenant Status

Update tenant status (active, suspended, trial).

**Endpoint:** `PATCH /tenants/{id}/status`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Request:**

```json
{
  "status": "suspended",
  "reason": "Payment overdue - 30 days"
}
```

**Response (200):**

```json
{
  "success": true,
  "message": "Status updated successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "status": "suspended"
  }
}
```

---

### 3.7 Validate Slug

Check if slug is available.

**Endpoint:** `GET /tenants/validate/slug`

**Query Parameters:**
- `slug` (required): The slug to validate

**Response (200):**

```json
{
  "success": true,
  "message": "Slug validation result",
  "data": true
}
```

---

### 3.8 Validate Domain

Check if custom domain is available.

**Endpoint:** `GET /tenants/validate/domain`

**Query Parameters:**
- `domain` (required): The domain to validate

**Response (200):**

```json
{
  "success": true,
  "message": "Domain validation result",
  "data": true
}
```

---

## 4. Module Management Endpoints

### 4.1 List Modules

Get all available system modules.

**Endpoint:** `GET /modules`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Response (200):**

```json
{
  "success": true,
  "message": "Modules retrieved successfully",
  "data": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "code": "attendance",
      "name": "Attendance Management",
      "description": "Track and manage student attendance records",
      "isActive": true,
      "requiredPlan": "basic"
    },
    {
      "id": "550e8400-e29b-41d4-a716-446655440001",
      "code": "grades",
      "name": "Grade Management",
      "description": "Manage student grades and academic performance",
      "isActive": true,
      "requiredPlan": "basic"
    }
  ]
}
```

---

### 4.2 Update Tenant Modules

Update enabled modules for a tenant.

**Endpoint:** `PUT /tenants/{id}/modules`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Request:**

```json
{
  "enabledModules": ["attendance", "grades", "schedule", "finance"]
}
```

**Response (200):**

```json
{
  "success": true,
  "message": "Modules updated successfully",
  "data": {
    "enabledModules": ["attendance", "grades", "schedule", "finance"]
  }
}
```

---

## 5. Subscription Management Endpoints

### 5.1 Get Subscription

Get tenant subscription details.

**Endpoint:** `GET /tenants/{id}/subscription`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Response (200):**

```json
{
  "success": true,
  "message": "Subscription retrieved successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "tenantId": "550e8400-e29b-41d4-a716-446655440000",
    "planType": "premium",
    "status": "active",
    "startDate": "2026-01-01",
    "endDate": "2027-01-01",
    "trialEndsAt": null,
    "billingCycle": "yearly",
    "amount": 499.99,
    "currency": "USD"
  }
}
```

---

### 5.2 Update Subscription

Update tenant subscription.

**Endpoint:** `PUT /tenants/{id}/subscription`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Request:**

```json
{
  "planType": "premium",
  "billingCycle": "yearly",
  "startDate": "2026-04-01",
  "amount": 499.99,
  "currency": "USD"
}
```

**Response (200):**

```json
{
  "success": true,
  "message": "Subscription updated successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "planType": "premium",
    "billingCycle": "yearly",
    "status": "active"
  }
}
```

---

## 6. Branding Management Endpoints

### 6.1 Upload Logo

Upload tenant logo.

**Endpoint:** `POST /tenants/{id}/branding/logo`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`  
**Content-Type:** `multipart/form-data`

**Form Data:**
- `file`: Image file (PNG/JPG/SVG, max 5MB)

**Response (200):**

```json
{
  "success": true,
  "message": "Logo uploaded successfully",
  "data": {
    "logoUrl": "https://storage.schoolpeak.com/tenants/550e8400/logo.png"
  }
}
```

---

### 6.2 Upload Favicon

Upload tenant favicon.

**Endpoint:** `POST /tenants/{id}/branding/favicon`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`  
**Content-Type:** `multipart/form-data`

**Form Data:**
- `file`: Image file (ICO/PNG, max 1MB)

**Response (200):**

```json
{
  "success": true,
  "message": "Favicon uploaded successfully",
  "data": {
    "faviconUrl": "https://storage.schoolpeak.com/tenants/550e8400/favicon.ico"
  }
}
```

---

### 6.3 Update Colors

Update tenant brand colors.

**Endpoint:** `PUT /tenants/{id}/branding/colors`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Request:**

```json
{
  "primaryColor": "#3B82F6",
  "secondaryColor": "#10B981"
}
```

**Response (200):**

```json
{
  "success": true,
  "message": "Colors updated successfully",
  "data": {
    "primaryColor": "#3B82F6",
    "secondaryColor": "#10B981"
  }
}
```

---

## 7. Statistics & Analytics Endpoints

### 7.1 Dashboard Overview

Get system-wide overview statistics.

**Endpoint:** `GET /dashboard/overview`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Response (200):**

```json
{
  "success": true,
  "message": "Dashboard statistics retrieved",
  "data": {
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
}
```

---

### 7.2 Tenant Statistics

Get per-tenant usage statistics.

**Endpoint:** `GET /tenants/{id}/statistics`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Response (200):**

```json
{
  "success": true,
  "message": "Tenant statistics retrieved",
  "data": {
    "tenantId": "550e8400-e29b-41d4-a716-446655440000",
    "userCount": 1250,
    "studentCount": 1000,
    "staffCount": 250,
    "storageUsed": "45.2 GB",
    "apiCallsThisMonth": 125000,
    "lastActivity": "2026-03-16T09:45:00Z"
  }
}
```

---

### 7.3 Tenant Growth Data

Get tenant growth over time.

**Endpoint:** `GET /statistics/growth`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Query Parameters:**
- `period` (optional): Period type (week, month, year)

**Response (200):**

```json
{
  "success": true,
  "message": "Growth data retrieved",
  "data": {
    "period": "month",
    "data": [
      {"date": "2026-01", "count": 100},
      {"date": "2026-02", "count": 120},
      {"date": "2026-03", "count": 150}
    ]
  }
}
```

---

## 8. Audit Logs Endpoints

### 8.1 List Audit Logs

Get audit logs with filtering.

**Endpoint:** `GET /audit-logs`

**Headers:** `Authorization: Bearer <JWT_TOKEN>`

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| page | int | No | Page number (default: 0) |
| size | int | No | Page size (default: 20) |
| tenantId | UUID | No | Filter by tenant |
| userId | UUID | No | Filter by user |
| action | string | No | Filter by action type |
| entityType | string | No | Filter by entity type |
| startDate | date | No | Filter start date |
| endDate | date | No | Filter end date |

**Response (200):**

```json
{
  "success": true,
  "message": "Audit logs retrieved",
  "data": {
    "content": [
      {
        "id": "550e8400-e29b-41d4-a716-446655440000",
        "tenantId": "550e8400-e29b-41d4-a716-446655440001",
        "userId": "550e8400-e29b-41d4-a716-446655440002",
        "action": "CREATE",
        "entityType": "Tenant",
        "entityId": "550e8400-e29b-41d4-a716-446655440001",
        "oldValues": null,
        "newValues": {"name": "New School", "slug": "new-school"},
        "ipAddress": "192.168.1.1",
        "userAgent": "Mozilla/5.0...",
        "createdAt": "2026-03-17T10:00:00Z"
      }
    ],
    "totalElements": 5000,
    "totalPages": 250,
    "size": 20,
    "number": 0
  }
}
```

---

## 9. Rate Limiting

| Endpoint Category | Rate Limit |
|-------------------|------------|
| Read operations | 100 requests/minute |
| Write operations | 20 requests/minute |
| File uploads | 10 requests/minute |

---

## 10. Error Codes

| Code | Description |
|------|-------------|
| 400 | Bad Request - Invalid input |
| 401 | Unauthorized - Invalid or missing token |
| 403 | Forbidden - Insufficient permissions |
| 404 | Not Found - Resource not found |
| 409 | Conflict - Duplicate entry |
| 429 | Too Many Requests - Rate limit exceeded |
| 500 | Internal Server Error |

---

## 11. Swagger UI

Access the interactive API documentation at:

```
Development: http://localhost:8080/swagger-ui.html
Production: https://api.schoolpeak.com/swagger-ui.html
```

---

**Document Version:** 1.0  
**Last Updated:** 2026-03-17  
**Maintained By:** School Peak Development Team
