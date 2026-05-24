package com.rupp.tola.dev.scoring_management_system.dto.request;

import lombok.Data;

import java.util.UUID;
@Data
public class AttendanceAdminApproveRequest {
    private UUID id;
    private UUID approveId;
    private String rejectReason;
    private String approvedType;
}
