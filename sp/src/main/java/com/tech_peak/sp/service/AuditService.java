package com.tech_peak.sp.service;

import com.tech_peak.sp.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public interface AuditService {

    AuditLog logAction(UUID userId, String action, String entityType, UUID entityId,
                       Map<String, Object> oldValues, Map<String, Object> newValues,
                       String description);

    AuditLog logAction(UUID userId, String action, String entityType, UUID entityId,
                       Map<String, Object> oldValues, Map<String, Object> newValues);

    Page<AuditLog> getAuditLogs(Pageable pageable);

    Page<AuditLog> getAuditLogsByEntityType(String entityType, Pageable pageable);

    Page<AuditLog> getAuditLogsByEntityId(UUID entityId, Pageable pageable);

    Page<AuditLog> searchAuditLogs(String entityType, UUID entityId, UUID userId,
                                   String action, Instant startDate, Instant endDate,
                                   Pageable pageable);
}
