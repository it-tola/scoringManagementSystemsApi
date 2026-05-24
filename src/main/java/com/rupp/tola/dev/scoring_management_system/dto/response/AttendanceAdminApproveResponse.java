package com.rupp.tola.dev.scoring_management_system.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;
@Data
public class AttendanceAdminApproveResponse {

    private UUID id;

    private String reason;

    private String rejectReason;

    private LocalDateTime requestDate;

    private LocalDateTime approvedDate;

    private String requestType;

    private String approvedType;

    private UUID user;

    private String approvedName;

    private String requestName;

    private UUID approvedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}