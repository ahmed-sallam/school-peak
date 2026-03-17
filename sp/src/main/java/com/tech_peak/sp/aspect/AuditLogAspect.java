package com.tech_peak.sp.aspect;

import com.tech_peak.sp.annotation.Auditable;
import com.tech_peak.sp.entity.AuditLog;
import com.tech_peak.sp.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final AuditService auditService;

    @AfterReturning(pointcut = "@annotation(com.tech_peak.sp.annotation.Auditable)", returning = "result")
    public void logAudit(JoinPoint joinPoint, Object result) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            Auditable auditable = method.getAnnotation(Auditable.class);

            UUID userId = getCurrentUserId();
            String action = auditable.action();
            String entityType = auditable.entityType();

            if (entityType.isEmpty()) {
                entityType = inferEntityType(signature.getDeclaringType().getSimpleName());
            }

            Map<String, Object> newValues = null;
            UUID entityId = null;

            if (auditable.logResult() && result != null) {
                newValues = extractValues(result);
                entityId = extractEntityId(result);
            }

            Map<String, Object> oldValues = extractOldValues(joinPoint.getArgs());

            auditService.logAction(userId, action, entityType, entityId, oldValues, newValues);

        } catch (Exception e) {
            // Log error but don't fail the main operation
        }
    }

    private UUID getCurrentUserId() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.User) {
                return UUID.fromString(((org.springframework.security.core.userdetails.User) auth.getPrincipal()).getUsername());
            }
        } catch (Exception ignored) {
        }
        return UUID.fromString("00000000-0000-0000-0000-000000000000");
    }

    private String inferEntityType(String className) {
        if (className.contains("Controller")) {
            return className.replace("Controller", "");
        }
        return className;
    }

    private Map<String, Object> extractValues(Object obj) {
        Map<String, Object> values = new HashMap<>();
        if (obj == null) return values;

        try {
            for (Method method : obj.getClass().getMethods()) {
                if (method.getName().startsWith("get") && !method.getName().equals("getClass")) {
                    String fieldName = method.getName().substring(3);
                    fieldName = fieldName.substring(0, 1).toLowerCase() + fieldName.substring(1);
                    Object value = method.invoke(obj);
                    if (value != null && isSimpleType(value)) {
                        values.put(fieldName, value);
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return values;
    }

    private UUID extractEntityId(Object obj) {
        if (obj == null) return null;

        try {
            for (Method method : obj.getClass().getMethods()) {
                if (method.getName().equals("getId")) {
                    Object value = method.invoke(obj);
                    if (value instanceof UUID) {
                        return (UUID) value;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return null;
    }

    private Map<String, Object> extractOldValues(Object[] args) {
        Map<String, Object> oldValues = new HashMap<>();
        if (args == null || args.length == 0) return oldValues;

        for (Object arg : args) {
            if (arg != null && isSimpleType(arg)) {
                oldValues.put(arg.getClass().getSimpleName(), arg.toString());
            }
        }

        return oldValues;
    }

    private boolean isSimpleType(Object obj) {
        if (obj == null) return false;
        Class<?> type = obj.getClass();
        return type.isPrimitive()
                || type == String.class
                || type == Integer.class
                || type == Long.class
                || type == Boolean.class
                || type == UUID.class
                || Number.class.isAssignableFrom(type);
    }
}
