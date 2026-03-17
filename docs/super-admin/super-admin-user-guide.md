# School Peak - Super Admin User Manual

**Document ID:** SA-USER-001  
**Version:** 1.0  
**Last Updated:** 2026-03-17

---

## 1. Introduction

Welcome to the School Peak Super Admin Module. This manual provides comprehensive instructions for platform administrators to manage tenants, subscriptions, modules, and system settings.

---

## 2. Getting Started

### 2.1 Accessing the Super Admin Panel

1. Navigate to: `https://schoolpeak.com/super-admin`
2. Enter your admin email
3. Check your email for the OTP (One-Time Password)
4. Enter the OTP to login
5. If MFA is enabled, enter your authenticator code

### 2.2 Dashboard Overview

The dashboard provides an at-a-glance view of your platform:

- **Total Tenants**: Number of schools using the platform
- **Active Tenants**: Schools with active subscriptions
- **Trial Tenants**: Schools on trial period
- **Suspended Tenants**: Suspended accounts
- **New This Month**: Tenants added in the current month
- **Plan Distribution**: Breakdown by subscription plan

---

## 3. Tenant Management

### 3.1 Viewing Tenants

1. Navigate to **Tenants** in the sidebar
2. Use filters to search by:
   - Status (Active, Suspended, Trial)
   - Plan Type (Basic, Standard, Premium)
   - Name or Slug
3. Click on a tenant to view details

### 3.2 Creating a New Tenant

1. Click **+ New Tenant** button
2. Fill in the required fields:
   - **Name**: School's display name
   - **Slug**: URL-friendly identifier (e.g., `springfield-academy`)
   - **Custom Domain**: Optional (e.g., `school.springfield.edu`)
   - **Plan Type**: Basic, Standard, or Premium
   - **Modules**: Select modules based on plan
3. Click **Create Tenant**
4. System will:
   - Create database schema
   - Generate tenant credentials
   - Send welcome email

### 3.3 Editing a Tenant

1. Navigate to tenant list
2. Click on the tenant name
3. Click **Edit** button
4. Modify desired fields:
   - Name and branding
   - Primary/Secondary colors
   - Enabled modules
5. Click **Save Changes**

### 3.4 Managing Tenant Status

| Status | Description | Access |
|--------|-------------|--------|
| Trial | 14-day trial period | Full access |
| Active | Paid subscription | Full access |
| Suspended | Account suspended | No access |

To change status:
1. Open tenant details
2. Click **Change Status**
3. Select new status
4. Enter reason for change
5. Confirm

### 3.5 Deleting a Tenant

1. Open tenant details
2. Click **Delete**
3. Confirm deletion (soft delete - data retained 30 days)

---

## 4. Module Management

### 4.1 Available Modules

| Module | Description | Required Plan |
|--------|-------------|---------------|
| Attendance | Track student attendance | Basic |
| Grades | Manage grades and transcripts | Basic |
| Schedule | Class scheduling | Standard |
| Finance | Tuition and payments | Premium |
| Communication | Parent messaging | Standard |
| Reports | Advanced analytics | Premium |

### 4.2 Enabling/Disabling Modules

1. Open tenant details
2. Navigate to **Modules** section
3. Toggle modules on/off
4. Plan restrictions apply automatically:
   - Premium modules disabled for Basic plans
   - Standard modules show warning for Basic plans

---

## 5. Subscription Management

### 5.1 Viewing Subscriptions

1. Open tenant details
2. Navigate to **Subscription** tab
3. View current plan, billing cycle, and dates

### 5.2 Updating Subscriptions

1. Click **Edit Subscription**
2. Modify:
   - Plan Type (upgrade/downgrade)
   - Billing Cycle (monthly/yearly)
   - Start Date
   - Amount
3. Click **Save**

### 5.3 Trial Periods

- Default trial: 14 days
- Trial can be extended once for 7 days
- Warning email sent 3 days before trial ends

---

## 6. Branding Configuration

### 6.1 Logo & Favicon

1. Open tenant details
2. Navigate to **Branding** section
3. Upload Logo:
   - Formats: PNG, JPG, SVG
   - Max size: 5MB
   - Recommended: 200x200px
4. Upload Favicon:
   - Formats: ICO, PNG
   - Max size: 1MB
   - Recommended: 32x32px

### 6.2 Brand Colors

1. Click color picker
2. Select primary color
3. Select secondary color
4. Preview updates in real-time
5. Click **Save**

---

## 7. Statistics & Analytics

### 7.1 Dashboard Overview

View platform-wide statistics:
- Total tenant count
- Tenant growth over time
- Plan distribution

### 7.2 Tenant Statistics

Per-tenant metrics:
- User count
- Student count
- Staff count
- Storage used
- API calls
- Last activity

### 7.3 Audit Logs

View all administrative actions:
1. Navigate to **Audit Logs**
2. Filter by:
   - Date range
   - Tenant
   - User
   - Action type
3. View details of each action

---

## 8. Security

### 8.1 Authentication

- OTP-based login (email)
- Optional MFA (TOTP)
- JWT tokens with 15-minute expiry

### 8.2 Authorization Roles

| Role | Permissions |
|------|-------------|
| Super Admin | Full access |
| Admin | Manage tenants, no delete |
| Viewer | Read-only access |

### 8.3 Audit Logging

All actions are automatically logged:
- Create/Update/Delete operations
- Status changes
- Login attempts
- Configuration changes

---

## 9. Troubleshooting

### 9.1 Common Issues

| Issue | Solution |
|-------|----------|
| Cannot create tenant | Check slug uniqueness |
| Logo upload fails | Verify file size < 5MB |
| Module not available | Check plan type |
| Login fails | Check OTP or MFA code |

### 9.2 Support

For additional support:
- Email: support@schoolpeak.com
- Documentation: docs.schoolpeak.com

---

## 10. Best Practices

1. **Regular Reviews**: Review tenant subscriptions monthly
2. **Monitor Usage**: Track API calls and storage
3. **Backup Verification**: Test backup restoration quarterly
4. **Security**: Review audit logs weekly
5. **Updates**: Keep platform updated with latest releases

---

**Document Version:** 1.0  
**Last Updated:** 2026-03-17  
**Maintained By:** School Peak Development Team
