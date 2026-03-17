# School Peak

A multi-tenant school management system built with Spring Boot (Java 21) and Next.js 16.

---

## Overview

School Peak is a comprehensive school management platform that enables educational institutions to manage their operations efficiently through a modern, cloud-based SaaS solution.

### Key Features

- **Multi-Tenancy**: Support for multiple schools with isolated data schemas
- **Tenant Management**: Easy onboarding and management of school accounts
- **Subscription Management**: Flexible plans (Basic, Standard, Premium)
- **Module System**: Extensible feature modules based on subscription tier
- **Branding**: Customizable branding per tenant
- **Analytics**: Dashboard with platform-wide statistics

---

## Tech Stack

### Backend

- **Java 21** with Spring Boot 4.0.3
- **PostgreSQL 16** for multi-tenant data storage
- **Spring Data JPA** / Hibernate
- **Flyway** for database migrations
- **JWT** authentication with OTP support
- **MinIO** for file storage

### Frontend

- **Next.js 16** (App Router)
- **React 19**
- **TypeScript**
- **Tailwind CSS 4**
- **Shadcn UI** components

---

## Project Structure

```
school_peak/
├── sp/                         # Backend (Spring Boot)
│   ├── src/main/java/         # Java source code
│   │   └── com/tech_peak/sp/
│   │       ├── config/        # Configuration classes
│   │       ├── controller/    # REST controllers
│   │       ├── dto/          # Data transfer objects
│   │       ├── entity/       # JPA entities
│   │       ├── repository/   # Data repositories
│   │       ├── service/     # Business logic
│   │       ├── security/    # Security components
│   │       └── exception/   # Exception handlers
│   └── src/main/resources/
│       └── db/migration/    # Flyway migrations
│
├── sp_nextjs/                 # Frontend (Next.js)
│   ├── app/                  # App Router pages
│   ├── components/          # React components
│   ├── hooks/               # Custom React hooks
│   ├── lib/                 # Utilities
│   ├── services/            # API services
│   └── types/               # TypeScript types
│
├── docs/                     # Documentation
│   ├── super-admin-module-prd.md
│   ├── super-admin-implementation-plan.md
│   ├── database-schema.md
│   ├── api-documentation.md
│   ├── deployment-guide.md
│   └── super-admin-user-guide.md
│
└── plans/                   # Implementation plans
```

---

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+
- Node.js 20+
- PostgreSQL 16+
- MinIO (optional, for file storage)

### Backend Setup

```bash
# Navigate to backend directory
cd sp

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### Frontend Setup

```bash
# Navigate to frontend directory
cd sp_nextjs

# Install dependencies
npm install

# Run development server
npm run dev
```

The frontend will start on `http://localhost:3000`

---

## Documentation

| Document | Description |
|----------|-------------|
| [Super Admin PRD](./docs/super-admin-module-prd.md) | Product requirements |
| [Implementation Plan](./docs/super-admin-implementation-plan.md) | Development roadmap |
| [Database Schema](docs/super-admin/database-schema.md) | Database documentation |
| [API Documentation](docs/super-admin/api-documentation.md) | REST API reference |
| [Deployment Guide](docs/super-admin/deployment-guide.md) | Production deployment |
| [User Guide](docs/super-admin/super-admin-user-guide.md) | Admin manual |

---

## API Endpoints

### Authentication

```
POST /api/v1/super-admin/auth/login        - Request OTP
POST /api/v1/super-admin/auth/verify-otp  - Verify OTP
POST /api/v1/super-admin/auth/refresh-token - Refresh token
POST /api/v1/super-admin/auth/logout       - Logout
```

### Tenant Management

```
POST   /api/v1/super-admin/tenants         - Create tenant
GET    /api/v1/super-admin/tenants         - List tenants
GET    /api/v1/super-admin/tenants/{id}   - Get tenant
PUT    /api/v1/super-admin/tenants/{id}   - Update tenant
DELETE /api/v1/super-admin/tenants/{id}  - Delete tenant
PATCH  /api/v1/super-admin/tenants/{id}/status - Update status
```

### Module Management

```
GET    /api/v1/super-admin/modules              - List modules
PUT    /api/v1/super-admin/tenants/{id}/modules - Update modules
```

### Subscription

```
GET    /api/v1/super-admin/tenants/{id}/subscription - Get subscription
PUT    /api/v1/super-admin/tenants/{id}/subscription - Update subscription
```

### Branding

```
POST   /api/v1/super-admin/tenants/{id}/branding/logo     - Upload logo
POST   /api/v1/super-admin/tenants/{id}/branding/favicon  - Upload favicon
PUT    /api/v1/super-admin/tenants/{id}/branding/colors  - Update colors
```

### Statistics

```
GET    /api/v1/super-admin/dashboard/overview            - Dashboard stats
GET    /api/v1/super-admin/tenants/{id}/statistics      - Tenant stats
```

### Audit

```
GET    /api/v1/super-admin/audit-logs                    - List audit logs
```

---

## Security

- JWT-based authentication with short-lived tokens
- OTP-based login (passwordless)
- Role-based access control (Super Admin, Admin, Viewer)
- All administrative actions are audit logged
- Tenant data isolation via PostgreSQL schemas

---

## License

Proprietary - All rights reserved

---

## Support

- Email: support@schoolpeak.com
- Documentation: docs.schoolpeak.com
