package com.tech_peak.sp.repository;

import com.tech_peak.sp.entity.SuperAdminUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SuperAdminUserRepository extends JpaRepository<SuperAdminUser, UUID> {

    Optional<SuperAdminUser> findByEmail(String email);

    boolean existsByEmail(String email);
}
