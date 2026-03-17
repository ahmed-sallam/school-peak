package com.tech_peak.sp.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SchemaProvisioningService Tests")
class SchemaProvisioningServiceTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query query;

    @InjectMocks
    private SchemaProvisioningService schemaProvisioningService;

    @Nested
    @DisplayName("createTenantSchema")
    class CreateTenantSchemaTests {

        @Test
        @DisplayName("Should create schema successfully")
        void shouldCreateSchemaSuccessfully() {
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(query.executeUpdate()).thenReturn(0);

            schemaProvisioningService.createTenantSchema("tenant_test");

            verify(entityManager).createNativeQuery("CREATE SCHEMA IF NOT EXISTS \"tenant_test\"");
        }
    }

    @Nested
    @DisplayName("dropTenantSchema")
    class DropTenantSchemaTests {

        @Test
        @DisplayName("Should drop schema successfully")
        void shouldDropSchemaSuccessfully() {
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(query.executeUpdate()).thenReturn(0);

            schemaProvisioningService.dropTenantSchema("tenant_test");

            verify(entityManager).createNativeQuery("DROP SCHEMA IF EXISTS \"tenant_test\" CASCADE");
        }
    }

    @Nested
    @DisplayName("schemaExists")
    class SchemaExistsTests {

        @Test
        @DisplayName("Should return true when schema exists")
        void shouldReturnTrueWhenSchemaExists() {
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(query.setParameter(anyString(), any())).thenReturn(query);
            when(query.getSingleResult()).thenReturn(true);

            boolean result = schemaProvisioningService.schemaExists("tenant_test");

            org.junit.jupiter.api.Assertions.assertTrue(result);
        }

        @Test
        @DisplayName("Should return false when schema does not exist")
        void shouldReturnFalseWhenSchemaDoesNotExist() {
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(query.setParameter(anyString(), any())).thenReturn(query);
            when(query.getSingleResult()).thenReturn(false);

            boolean result = schemaProvisioningService.schemaExists("tenant_test");

            org.junit.jupiter.api.Assertions.assertFalse(result);
        }
    }
}
