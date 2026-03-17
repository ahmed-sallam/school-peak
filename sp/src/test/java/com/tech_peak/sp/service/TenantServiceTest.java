package com.tech_peak.sp.service;

import com.tech_peak.sp.dto.tenant.*;
import com.tech_peak.sp.entity.Tenant;
import com.tech_peak.sp.enums.PlanType;
import com.tech_peak.sp.enums.TenantStatus;
import com.tech_peak.sp.exception.ApiException;
import com.tech_peak.sp.repository.TenantRepository;
import com.tech_peak.sp.service.impl.TenantServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TenantService Tests")
class TenantServiceTest {

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private SchemaProvisioningService schemaProvisioningService;

    @InjectMocks
    private TenantServiceImpl tenantService;

    private Tenant testTenant;
    private CreateTenantRequest createRequest;
    private UpdateTenantRequest updateRequest;
    private StatusChangeRequest statusChangeRequest;

    @BeforeEach
    void setUp() {
        UUID id = UUID.randomUUID();
        testTenant = new Tenant();
        testTenant.setId(id);
        testTenant.setName("Test School");
        testTenant.setSlug("test-school");
        testTenant.setSchemaName("tenant_test_school");
        testTenant.setStatus(TenantStatus.TRIAL);
        testTenant.setPlanType(PlanType.BASIC);
        testTenant.setPrimaryColor("#3B82F6");
        testTenant.setSecondaryColor("#10B981");
        testTenant.setEnabledModules(List.of("attendance", "grades"));
        testTenant.setCreatedAt(Instant.now());
        testTenant.setUpdatedAt(Instant.now());

        createRequest = new CreateTenantRequest();
        createRequest.setName("New School");
        createRequest.setSlug("new-school");
        createRequest.setPlanType(PlanType.STANDARD);
        createRequest.setEnabledModules(Arrays.asList("attendance", "grades", "schedule"));

        updateRequest = new UpdateTenantRequest();
        updateRequest.setName("Updated School");
        updateRequest.setPlanType(PlanType.PREMIUM);
        updateRequest.setPrimaryColor("#FF0000");

        statusChangeRequest = new StatusChangeRequest();
        statusChangeRequest.setStatus(TenantStatus.ACTIVE);
        statusChangeRequest.setReason("Payment received");
    }

    @Nested
    @DisplayName("createTenant")
    class CreateTenantTests {

        @Test
        @DisplayName("Should create tenant successfully with valid request")
        void shouldCreateTenantSuccessfully() {
            when(tenantRepository.existsBySlug(anyString())).thenReturn(false);
            when(tenantRepository.existsBySchemaName(anyString())).thenReturn(false);
            when(tenantRepository.save(any(Tenant.class))).thenReturn(testTenant);

            TenantResponse response = tenantService.createTenant(createRequest);

            assertThat(response).isNotNull();
            assertThat(response.getName()).isEqualTo(testTenant.getName());
            assertThat(response.getSlug()).isEqualTo(testTenant.getSlug());
            verify(schemaProvisioningService).createTenantSchema(anyString());
            verify(tenantRepository).save(any(Tenant.class));
        }

        @Test
        @DisplayName("Should throw conflict exception when slug already exists")
        void shouldThrowConflictWhenSlugExists() {
            when(tenantRepository.existsBySlug(anyString())).thenReturn(true);

            assertThatThrownBy(() -> tenantService.createTenant(createRequest))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("Slug already exists");

            verify(schemaProvisioningService, never()).createTenantSchema(anyString());
        }

        @Test
        @DisplayName("Should throw conflict when custom domain already exists")
        void shouldThrowConflictWhenCustomDomainExists() {
            createRequest.setCustomDomain("test.school.com");
            when(tenantRepository.existsBySlug(anyString())).thenReturn(false);
            when(tenantRepository.existsByCustomDomain(anyString())).thenReturn(true);

            assertThatThrownBy(() -> tenantService.createTenant(createRequest))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("Custom domain already exists");

            verify(schemaProvisioningService, never()).createTenantSchema(anyString());
        }

        @Test
        @DisplayName("Should throw conflict when schema name already exists")
        void shouldThrowConflictWhenSchemaNameExists() {
            when(tenantRepository.existsBySlug(anyString())).thenReturn(false);
            when(tenantRepository.existsBySchemaName(anyString())).thenReturn(true);

            assertThatThrownBy(() -> tenantService.createTenant(createRequest))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("Schema name already exists");

            verify(schemaProvisioningService, never()).createTenantSchema(anyString());
        }
    }

    @Nested
    @DisplayName("getTenantById")
    class GetTenantByIdTests {

        @Test
        @DisplayName("Should return tenant when found")
        void shouldReturnTenantWhenFound() {
            when(tenantRepository.findById(testTenant.getId())).thenReturn(Optional.of(testTenant));

            TenantResponse response = tenantService.getTenantById(testTenant.getId());

            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(testTenant.getId());
            assertThat(response.getName()).isEqualTo(testTenant.getName());
        }

        @Test
        @DisplayName("Should throw not found when tenant does not exist")
        void shouldThrowNotFoundWhenTenantDoesNotExist() {
            UUID randomId = UUID.randomUUID();
            when(tenantRepository.findById(randomId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> tenantService.getTenantById(randomId))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("Tenant not found");
        }

        @Test
        @DisplayName("Should throw not found when tenant is deleted")
        void shouldThrowNotFoundWhenTenantIsDeleted() {
            testTenant.setDeleted(true);
            when(tenantRepository.findById(testTenant.getId())).thenReturn(Optional.of(testTenant));

            assertThatThrownBy(() -> tenantService.getTenantById(testTenant.getId()))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("Tenant not found");
        }
    }

    @Nested
    @DisplayName("listTenants")
    class ListTenantsTests {

        @Test
        @DisplayName("Should return paginated list of tenants")
        void shouldReturnPaginatedListOfTenants() {
            Pageable pageable = PageRequest.of(0, 20, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));
            Page<Tenant> tenantPage = new PageImpl<>(List.of(testTenant), pageable, 1);
            
            when(tenantRepository.findAllActive(pageable)).thenReturn(tenantPage);

            TenantFilterRequest filter = new TenantFilterRequest();
            filter.setPage(0);
            filter.setSize(20);

            Page<TenantResponse> result = tenantService.listTenants(filter);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
        }

        @Test
        @DisplayName("Should filter by search term")
        void shouldFilterBySearchTerm() {
            Pageable pageable = PageRequest.of(0, 20);
            Page<Tenant> tenantPage = new PageImpl<>(List.of(testTenant), pageable, 1);
            
            when(tenantRepository.searchTenants(anyString(), any(Pageable.class))).thenReturn(tenantPage);

            TenantFilterRequest filter = new TenantFilterRequest();
            filter.setSearch("test");
            filter.setPage(0);
            filter.setSize(20);

            Page<TenantResponse> result = tenantService.listTenants(filter);

            assertThat(result).isNotNull();
            verify(tenantRepository).searchTenants(eq("test"), any(Pageable.class));
        }

        @Test
        @DisplayName("Should filter by status")
        void shouldFilterByStatus() {
            Pageable pageable = PageRequest.of(0, 20);
            Page<Tenant> tenantPage = new PageImpl<>(List.of(testTenant), pageable, 1);
            
            when(tenantRepository.findByStatus(any(), any(Pageable.class))).thenReturn(tenantPage);

            TenantFilterRequest filter = new TenantFilterRequest();
            filter.setStatus(TenantStatus.ACTIVE);
            filter.setPage(0);
            filter.setSize(20);

            Page<TenantResponse> result = tenantService.listTenants(filter);

            assertThat(result).isNotNull();
            verify(tenantRepository).findByStatus(eq(TenantStatus.ACTIVE), any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("updateTenant")
    class UpdateTenantTests {

        @Test
        @DisplayName("Should update tenant successfully")
        void shouldUpdateTenantSuccessfully() {
            when(tenantRepository.findById(testTenant.getId())).thenReturn(Optional.of(testTenant));
            when(tenantRepository.save(any(Tenant.class))).thenReturn(testTenant);

            TenantResponse response = tenantService.updateTenant(testTenant.getId(), updateRequest);

            assertThat(response).isNotNull();
            verify(tenantRepository).save(any(Tenant.class));
        }

        @Test
        @DisplayName("Should throw not found when updating non-existent tenant")
        void shouldThrowNotFoundWhenUpdatingNonExistentTenant() {
            UUID randomId = UUID.randomUUID();
            when(tenantRepository.findById(randomId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> tenantService.updateTenant(randomId, updateRequest))
                    .isInstanceOf(ApiException.class);
        }
    }

    @Nested
    @DisplayName("deleteTenant")
    class DeleteTenantTests {

        @Test
        @DisplayName("Should soft delete tenant successfully")
        void shouldSoftDeleteTenantSuccessfully() {
            when(tenantRepository.findById(testTenant.getId())).thenReturn(Optional.of(testTenant));
            when(tenantRepository.save(any(Tenant.class))).thenReturn(testTenant);

            tenantService.deleteTenant(testTenant.getId());

            verify(tenantRepository).save(argThat(tenant -> 
                tenant.getDeleted() == true && 
                tenant.getDeletedAt() != null
            ));
        }

        @Test
        @DisplayName("Should throw not found when deleting non-existent tenant")
        void shouldThrowNotFoundWhenDeletingNonExistentTenant() {
            UUID randomId = UUID.randomUUID();
            when(tenantRepository.findById(randomId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> tenantService.deleteTenant(randomId))
                    .isInstanceOf(ApiException.class);
        }
    }

    @Nested
    @DisplayName("updateStatus")
    class UpdateStatusTests {

        @Test
        @DisplayName("Should update tenant status successfully")
        void shouldUpdateTenantStatusSuccessfully() {
            when(tenantRepository.findById(testTenant.getId())).thenReturn(Optional.of(testTenant));
            when(tenantRepository.save(any(Tenant.class))).thenReturn(testTenant);

            TenantResponse response = tenantService.updateStatus(testTenant.getId(), statusChangeRequest);

            assertThat(response).isNotNull();
            verify(tenantRepository).save(argThat(tenant -> 
                tenant.getStatus() == TenantStatus.ACTIVE
            ));
        }

        @Test
        @DisplayName("Should throw not found when updating status of non-existent tenant")
        void shouldThrowNotFoundWhenUpdatingStatusOfNonExistentTenant() {
            UUID randomId = UUID.randomUUID();
            when(tenantRepository.findById(randomId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> tenantService.updateStatus(randomId, statusChangeRequest))
                    .isInstanceOf(ApiException.class);
        }
    }

    @Nested
    @DisplayName("validateSlug")
    class ValidateSlugTests {

        @Test
        @DisplayName("Should return true when slug is valid and not exists")
        void shouldReturnTrueWhenSlugIsValid() {
            when(tenantRepository.existsBySlug("new-slug")).thenReturn(false);

            boolean result = tenantService.validateSlug("new-slug");

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return false when slug already exists")
        void shouldReturnFalseWhenSlugExists() {
            when(tenantRepository.existsBySlug("existing-slug")).thenReturn(true);

            boolean result = tenantService.validateSlug("existing-slug");

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should return false when slug is null")
        void shouldReturnFalseWhenSlugIsNull() {
            boolean result = tenantService.validateSlug(null);

            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("validateCustomDomain")
    class ValidateCustomDomainTests {

        @Test
        @DisplayName("Should return true when custom domain is null")
        void shouldReturnTrueWhenCustomDomainIsNull() {
            boolean result = tenantService.validateCustomDomain(null);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return true when custom domain is valid and not exists")
        void shouldReturnTrueWhenCustomDomainIsValid() {
            when(tenantRepository.existsByCustomDomain("new.domain.com")).thenReturn(false);

            boolean result = tenantService.validateCustomDomain("new.domain.com");

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return false when custom domain already exists")
        void shouldReturnFalseWhenCustomDomainExists() {
            when(tenantRepository.existsByCustomDomain("existing.domain.com")).thenReturn(true);

            boolean result = tenantService.validateCustomDomain("existing.domain.com");

            assertThat(result).isFalse();
        }
    }
}
