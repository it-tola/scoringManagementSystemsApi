package com.rupp.tola.dev.scoring_management_system.mapper;

import com.rupp.tola.dev.scoring_management_system.dto.request.AttendanceAdminApproveRequest;
import com.rupp.tola.dev.scoring_management_system.dto.response.AttendanceAdminApproveResponse;
import com.rupp.tola.dev.scoring_management_system.entity.AttendanceRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttendanceAdminApproveMapper {

    @Mapping(target = "approveId.id", source = "approveId")
    @Mapping(target = "id",source = "id")
    @Mapping(target = "rejectReason",source = "rejectReason")
    @Mapping(target = "approvedType",source = "approvedType")
    AttendanceRequest toEntity(AttendanceAdminApproveRequest attendanceAdminApproveRequest);

    @Mapping(target = "id",source = "id")
    @Mapping(target = "reason",source = "reason")
    @Mapping(target = "requestDate",source = "requestDate")
    @Mapping(target = "approvedDate",source = "approvedDate")
    @Mapping(target = "requestType",source = "requestType")
    @Mapping(target = "approvedType",source = "approvedType")
    @Mapping(target = "user",source = "user.id")
    @Mapping(target = "approvedBy",source = "user.id")
    @Mapping(target = "createdAt",source = "createdAt")
    @Mapping(target = "updatedAt",source = "updatedAt")
    @Mapping(target = "approvedName",source = "user.fullName")
    @Mapping(target = "requestName",source = "user.fullName")
    AttendanceAdminApproveResponse toResponse(AttendanceRequest attendanceAdminApproveRequest);
}
