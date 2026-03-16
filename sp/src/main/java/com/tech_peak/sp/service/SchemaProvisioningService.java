package com.tech_peak.sp.service;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchemaProvisioningService {

    private final EntityManager entityManager;

    @Transactional
    public void createTenantSchema(String schemaName) {
        log.info("Creating schema: {}", schemaName);
        String createSchema = "CREATE SCHEMA IF NOT EXISTS \"" + schemaName + "\"";
        entityManager.createNativeQuery(createSchema).executeUpdate();
        
        createTenantTables(schemaName);
        log.info("Schema {} created successfully", schemaName);
    }

    private void createTenantTables(String schemaName) {
        String usersTable = """
            CREATE TABLE IF NOT EXISTS \"%s\".users (
                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                email VARCHAR(255) UNIQUE NOT NULL,
                password_hash VARCHAR(255),
                full_name VARCHAR(255) NOT NULL,
                role VARCHAR(20) DEFAULT 'user',
                is_active BOOLEAN DEFAULT TRUE,
                created_at TIMESTAMPTZ DEFAULT NOW(),
                updated_at TIMESTAMPTZ DEFAULT NOW()
            )
            """.formatted(schemaName);
        entityManager.createNativeQuery(usersTable).executeUpdate();

        String studentsTable = """
            CREATE TABLE IF NOT EXISTS \"%s\".students (
                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                student_number VARCHAR(50) UNIQUE NOT NULL,
                first_name VARCHAR(100) NOT NULL,
                last_name VARCHAR(100) NOT NULL,
                gender VARCHAR(20),
                date_of_birth DATE,
                email VARCHAR(255),
                phone VARCHAR(50),
                address TEXT,
                grade VARCHAR(20),
                section VARCHAR(20),
                enrollment_date DATE,
                status VARCHAR(20) DEFAULT 'active',
                created_at TIMESTAMPTZ DEFAULT NOW(),
                updated_at TIMESTAMPTZ DEFAULT NOW()
            )
            """.formatted(schemaName);
        entityManager.createNativeQuery(studentsTable).executeUpdate();

        log.info("Created base tables in schema {}", schemaName);
    }

    @Transactional
    public void dropTenantSchema(String schemaName) {
        log.warn("Dropping schema: {}", schemaName);
        String dropSchema = "DROP SCHEMA IF EXISTS \"" + schemaName + "\" CASCADE";
        entityManager.createNativeQuery(dropSchema).executeUpdate();
        log.info("Schema {} dropped successfully", schemaName);
    }

    public boolean schemaExists(String schemaName) {
        String query = """
            SELECT EXISTS (
                SELECT FROM information_schema.schemata 
                WHERE schema_name = :schemaName
            )
            """;
        Object result = entityManager.createNativeQuery(query)
            .setParameter("schemaName", schemaName)
            .getSingleResult();
        return Boolean.TRUE.equals(result);
    }
}
