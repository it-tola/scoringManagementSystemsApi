package com.rupp.tola.dev.scoring_management_system.audit;

import com.rupp.tola.dev.scoring_management_system.entity.AuditLog;
import com.rupp.tola.dev.scoring_management_system.service.AuditLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

@Component
public class AuditListener {

    private static AuditLogService auditLogService;

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
            .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private static final Map<UUID, String> CACHE = new WeakHashMap<>();

    @Autowired
    public void setAuditLogService(AuditLogService service) {
        AuditListener.auditLogService = service;
    }

    // capture original state AFTER loading from DB
    @PostLoad
    public void postLoad(Object entity) {
        try {
            UUID id = extractId(entity);
            if (id != null) {
                CACHE.put(id, toJson(entity));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @PostPersist
    public void postPersist(Object entity) {
        // After entity is persisted, its ID (if generated) is available.
        saveAudit(entity, "INSERT", null, toJson(entity));
        try {
            UUID id = extractId(entity);
            if (id != null) {
                CACHE.put(id, toJson(entity));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @PreUpdate
    public void preUpdate(Object entity) {
        UUID id = extractId(entity);
        String oldData = id != null ? CACHE.get(id) : null;
        saveAudit(entity, "UPDATE", oldData, toJson(entity));
    }

    @PreRemove
    public void preRemove(Object entity) {
        UUID id = extractId(entity);
        String oldData = id != null ? CACHE.get(id) : null;
        saveAudit(entity, "DELETE", oldData, null);
        if (id != null) {
            CACHE.remove(id);
        }
    }

    private void saveAudit(Object entity, String action, String oldJson, String newJson) {

        try {
            if (entity instanceof AuditLog) return;
            AuditLog log = new AuditLog();
            log.setTableName(entity.getClass().getSimpleName());
            log.setAction(action);
            log.setChangeAt(LocalDateTime.now());

            log.setRecordId(extractId(entity));

            log.setOldData(oldJson);
            log.setNewData(newJson);

            auditLogService.saveAuditLog(log);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String toJson(Object obj) {
        try {
            if (obj == null) return null;

            Map<String, Object> safeMap = new HashMap<>();
            Class<?> currentClass = obj.getClass();

            while (currentClass != null && currentClass != Object.class) {
                for (Field field : currentClass.getDeclaredFields()) {
                    field.setAccessible(true);
                    
                    if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                        continue;
                    }

                    if (safeMap.containsKey(field.getName())) {
                        continue;
                    }

                    Object value = field.get(obj);

                    if (value == null) {
                        safeMap.put(field.getName(), null);
                        continue;
                    }

                    Class<?> type = field.getType();
                    boolean isSafeType = isIsSafeType(type);

                    if (isSafeType) {
                        safeMap.put(field.getName(), value);
                    } else {
                        safeMap.put(field.getName(), type.getSimpleName());
                    }

                }
                currentClass = currentClass.getSuperclass();
            }

            return mapper.writeValueAsString(safeMap);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static boolean isIsSafeType(Class<?> type) {
        String pkgName = type.getPackageName();

        return type.isPrimitive() || type.isEnum() || type.isArray() && type.getComponentType().isPrimitive() || pkgName.startsWith("java.lang") || pkgName.startsWith("java.time") || pkgName.startsWith("java.math") || type.getName().equals("java.util.UUID") || type.getName().equals("java.util.Date");
    }

    private UUID extractId(Object entity) {
        try {
            Class<?> currentClass = entity.getClass();
            while (currentClass != null && currentClass != Object.class) {
                for (Field field : currentClass.getDeclaredFields()) {

                    if (field.isAnnotationPresent(Id.class)) {
                        field.setAccessible(true);
                        Object value = field.get(entity);

                        if (value instanceof UUID) {
                            return (UUID) value;
                        }

                        if (value != null) {
                            return UUID.fromString(value.toString());
                        }
                    }
                }
                currentClass = currentClass.getSuperclass();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}