# School Peak - Deployment Guide

**Document ID:** SA-DEPLOY-001  
**Version:** 1.0  
**Last Updated:** 2026-03-17

---

## 1. Overview

This guide covers the deployment process for the School Peak multi-tenant platform, including backend (Spring Boot) and frontend (Next.js) components.

---

## 2. Prerequisites

### 2.1 System Requirements

| Component | Minimum | Recommended |
|-----------|---------|-------------|
| CPU | 4 cores | 8+ cores |
| RAM | 8 GB | 16+ GB |
| Storage | 50 GB SSD | 100+ GB SSD |
| OS | Ubuntu 22.04 LTS | Ubuntu 22.04 LTS |

### 2.2 Required Software

| Software | Version |
|----------|---------|
| Java | 21+ |
| Maven | 3.9+ |
| Node.js | 20+ |
| npm | 10+ |
| PostgreSQL | 16+ |
| MinIO | 2024+ |

---

## 3. Environment Configuration

### 3.1 Environment Variables

#### Backend (sp/)

Create `application-prod.yml`:

```yaml
server:
  port: 8080

spring:
  application:
    name: school-peak
  
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/school_peak
    username: ${DB_USERNAME:schoolpeak}
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
  
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        format_sql: false
        jdbc:
          batch_size: 20
  
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true

jwt:
  secret: ${JWT_SECRET}
  expiration: 900000
  refresh-expiration: 86400000

minio:
  endpoint: ${MINIO_ENDPOINT:localhost:9000}
  access-key: ${MINIO_ACCESS_KEY}
  secret-key: ${MINIO_SECRET_KEY}
  bucket: ${MINIO_BUCKET:schoolpeak}

logging:
  level:
    root: INFO
    com.tech_peak: INFO
  file:
    name: /var/log/school-peak/application.log
```

#### Frontend (sp_nextjs/)

Create `.env.production`:

```env
NEXT_PUBLIC_API_URL=https://api.schoolpeak.com/api/v1
NEXT_PUBLIC_APP_URL=https://schoolpeak.com
NEXT_PUBLIC_APP_NAME=School Peak
```

---

## 4. Database Setup

### 4.1 PostgreSQL Installation

```bash
# Install PostgreSQL
sudo apt update
sudo apt install postgresql-16

# Configure PostgreSQL
sudo -u postgres psql

# Create database
CREATE DATABASE school_peak;

# Create user
CREATE USER schoolpeak WITH PASSWORD 'your_secure_password';
GRANT ALL PRIVILEGES ON DATABASE school_peak TO schoolpeak;
GRANT ALL ON SCHEMA public TO schoolpeak;
```

### 4.2 MinIO Setup

```bash
# Using Docker
docker run -d \
  --name minio \
  -p 9000:9000 \
  -p 9001:9001 \
  -e MINIO_ROOT_USER=minioadmin \
  -e MINIO_ROOT_PASSWORD=minioadmin \
  -v /data/minio:/data \
  minio/minio server /data --console-address ":9001"

# Create bucket
mc alias set myminio http://localhost:9000 minioadmin minioadmin
mc mb myminio/schoolpeak
mc anonymous set download myminio/schoolpeak/public
```

---

## 5. Backend Deployment

### 5.1 Build Application

```bash
cd sp

# Build application
mvn clean package -DskipTests

# Verify build
ls -la target/*.jar
```

### 5.2 Create Systemd Service

Create `/etc/systemd/system/school-peak.service`:

```ini
[Unit]
Description=School Peak Backend
After=network.target postgresql.service

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/school-peak
ExecStart=/usr/bin/java -jar /opt/school-peak/school-peak.jar
Environment="JAVA_HOME=/usr/lib/jvm/java-21"
Environment="SPRING_PROFILES_ACTIVE=prod"
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

### 5.3 Deploy

```bash
# Copy jar file
sudo cp target/school-peak-0.0.1-SNAPSHOT.jar /opt/school-peak/school-peak.jar

# Set permissions
sudo chown -R www-data:www-data /opt/school-peak

# Reload systemd
sudo systemctl daemon-reload

# Start service
sudo systemctl start school-peak

# Check status
sudo systemctl status school-peak
```

---

## 6. Frontend Deployment

### 6.1 Build Application

```bash
cd sp_nextjs

# Install dependencies
npm install

# Build for production
npm run build

# Verify build output
ls -la .next
```

### 6.2 Deployment Options

#### Option A: Docker

Create `Dockerfile`:

```dockerfile
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY .. .
RUN npm run build

FROM node:20-alpine AS runner
WORKDIR /app
ENV NODE_ENV production
COPY --from=builder /app/public ./public
COPY --from=builder /app/.next/standalone ./
COPY --from=builder /app/.next/static ./.next/static
EXPOSE 3000
CMD ["node", "server.js"]
```

Build and run:

```bash
docker build -t schoolpeak-frontend .
docker run -d -p 3000:3000 --env-file .env.production schoolpeak-frontend
```

#### Option B: PM2

```bash
# Install PM2
npm install -g pm2

# Start application
pm2 start npm --name schoolpeak-frontend -- start

# Configure startup script
pm2 startup
pm2 save
```

---

## 7. Reverse Proxy (Nginx)

### 7.1 Nginx Configuration

Create `/etc/nginx/sites-available/schoolpeak`:

```nginx
upstream backend {
    server localhost:8080;
}

upstream frontend {
    server localhost:3000;
}

# Frontend
server {
    listen 80;
    server_name schoolpeak.com www.schoolpeak.com;

    location / {
        proxy_pass http://frontend;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
    }
}

# API
server {
    listen 80;
    server_name api.schoolpeak.com;

    location / {
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}

# SSL redirect (after certificate)
server {
    listen 443 ssl http2;
    server_name schoolpeak.com api.schoolpeak.com;
    
    ssl_certificate /etc/letsencrypt/live/schoolpeak.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/schoolpeak.com/privkey.pem;
    ssl_protocols TLSv1.2 TLSv1.3;
    
    # Include appropriate upstream blocks
}
```

Enable site:

```bash
sudo ln -s /etc/nginx/sites-available/schoolpeak /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

---

## 8. SSL Certificate

### 8.1 Let's Encrypt

```bash
# Install Certbot
sudo apt install certbot python3-certbot-nginx

# Obtain certificate
sudo certbot --nginx -d schoolpeak.com -d api.schoolpeak.com

# Auto-renewal
sudo certbot renew --dry-run
```

---

## 9. Monitoring & Logging

### 9.1 Application Monitoring

The application includes Spring Boot Actuator endpoints:

```
GET /actuator/health
GET /actuator/info
GET /actuator/metrics
```

### 9.2 Log Management

```bash
# View application logs
journalctl -u school-peak -f

# Log rotation configuration
sudo tee /etc/logrotate.d/school-peak <<EOF
/var/log/school-peak/*.log {
    daily
    missingok
    rotate 30
    compress
    delaycompress
    notifempty
    create 0640 www-data www-data
}
EOF
```

---

## 10. Backup & Recovery

### 10.1 Database Backup

```bash
# Create backup script
sudo tee /usr/local/bin/backup-db.sh <<EOF
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
pg_dump -U schoolpeak school_peak > /backup/schoolpeak_$DATE.sql
find /backup -type f -mtime +30 -delete
EOF

# Make executable
sudo chmod +x /usr/local/bin/backup-db.sh

# Add to crontab
0 2 * * * /usr/local/bin/backup-db.sh
```

### 10.2 Restore

```bash
# Restore from backup
pg_restore -U schoolpeak -d school_peak -c /backup/schoolpeak_20260317.sql
```

---

## 11. Security Checklist

- [ ] Update all default passwords
- [ ] Configure firewall (ufw)
- [ ] Enable SSL/TLS
- [ ] Set up log rotation
- [ ] Configure automated backups
- [ ] Review security headers
- [ ] Set up monitoring alerts

### 11.1 Firewall Configuration

```bash
# Configure UFW
sudo ufw allow 22    # SSH
sudo ufw allow 80    # HTTP
sudo ufw allow 443   # HTTPS
sudo ufw enable
```

---

## 12. Troubleshooting

### 12.1 Common Issues

| Issue | Solution |
|-------|----------|
| Application won't start | Check logs: `journalctl -u school-peak` |
| Database connection failed | Verify credentials and network access |
| File upload fails | Check MinIO connection and bucket permissions |
| Slow response times | Check database query performance and connection pool |

### 12.2 Health Check

```bash
# Backend health
curl http://localhost:8080/actuator/health

# Frontend health
curl http://localhost:3000
```

---

**Document Version:** 1.0  
**Last Updated:** 2026-03-17  
**Maintained By:** School Peak Development Team
