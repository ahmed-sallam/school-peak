package com.tech_peak.sp.service.impl;

import com.tech_peak.sp.entity.AuditLog;
import com.tech_peak.sp.repository.AuditLogRepository;
import com.tech_peak.sp.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public AuditLog logAction(UUID userId, String action, String entityType, UUID entityId,
                              Map<String, Object> oldValues, Map<String, Object> newValues,
                              String description) {
        AuditLog auditLog = AuditLog.builder()
                .userId(userId)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .oldValues(oldValues)
                .newValues(newValues)
                .description(description)
                .createdAt(Instant.now())
                .build();

        return auditLogRepository.save(auditLog);
    }

    @Override
    public AuditLog logAction(UUID userId, String action, String entityType, UUID entityId,
                              Map<String, Object> oldValues, Map<String, Object> newValues) {
        return logAction(userId, action, entityType, entityId, oldValues, newValues, null);
    }

    @Override
    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findByOrderByCreatedAtDesc(pageable);
    }

    @Override
    public Page<AuditLog> getAuditLogsByEntityType(String entityType, Pageable pageable) {
        return auditLogRepository.findByEntityTypeOrderByCreatedAtDesc(entityType, pageable);
    }

    @Override
    public Page<AuditLog> getAuditLogsByEntityId(UUID entityId, Pageable pageable) {
        return auditLogRepository.findByEntityIdOrderByCreatedAtDesc(entityId, pageable);
    }

    @Override
    public Page<AuditLog> searchAuditLogs(String entityType, UUID entityId, UUID userId,
                                          String action, Instant startDate, Instant endDate,
                                          Pageable pageable) {
        return auditLogRepository.searchAuditLogs(
                entityType, entityId, userId, action, startDate, endDate, pageable);
    }
}
