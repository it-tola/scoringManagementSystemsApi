package com.kh.rupp_dev.boukryuniversity.mapper;

import com.kh.rupp_dev.boukryuniversity.dto.response.AuditLogResponse;
import com.kh.rupp_dev.boukryuniversity.entity.AuditLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuditLogMapper {

    @Mapping(target = "recordId", expression = "java(auditLog.getRecordId() != null ? auditLog.getRecordId().toString() : null)")
    AuditLogResponse toResponse(AuditLog auditLog);
}