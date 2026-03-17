package com.tech_peak.sp.repository;

import com.tech_peak.sp.entity.Tenant;
import com.tech_peak.sp.enums.PlanType;
import com.tech_peak.sp.enums.TenantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    Optional<Tenant> findBySlug(String slug);

    Optional<Tenant> findBySchemaName(String schemaName);

    Optional<Tenant> findByCustomDomain(String customDomain);

    boolean existsBySlug(String slug);

    boolean existsBySchemaName(String schemaName);

    boolean existsByCustomDomain(String customDomain);

    @Query("SELECT t FROM Tenant t WHERE t.deleted = false")
    Page<Tenant> findAllActive(Pageable pageable);

    @Query("SELECT t FROM Tenant t WHERE t.deleted = false AND t.status = :status")
    Page<Tenant> findByStatus(@Param("status") TenantStatus status, Pageable pageable);

    @Query("SELECT t FROM Tenant t WHERE t.deleted = false AND t.planType = :planType")
    Page<Tenant> findByPlanType(@Param("planType") PlanType planType, Pageable pageable);

    @Query("SELECT t FROM Tenant t WHERE t.deleted = false AND " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.slug) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Tenant> searchTenants(@Param("search") String search, Pageable pageable);

    long countByStatus(TenantStatus status);

    long countByPlanType(PlanType planType);

    long countByDeletedFalse();

    @Query("SELECT COUNT(t) FROM Tenant t WHERE t.deleted = false AND t.createdAt >= :startDate")
    long countNewTenantsSince(@Param("startDate") java.time.Instant startDate);

    @Query("SELECT t.planType, COUNT(t) FROM Tenant t WHERE t.deleted = false GROUP BY t.planType")
    List<Object[]> countByPlanTypeGrouped();
}
