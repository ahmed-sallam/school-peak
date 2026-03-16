package com.tech_peak.sp.entity;

import com.tech_peak.sp.enums.SuperAdminRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "super_admin_users", schema = "public")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SuperAdminUser extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "password_hash")
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SuperAdminRole role = SuperAdminRole.ADMIN;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "last_login")
    private Instant lastLogin;

    @Column(name = "mfa_enabled")
    private Boolean mfaEnabled = false;

    @Column(name = "mfa_secret")
    private String mfaSecret;
}
