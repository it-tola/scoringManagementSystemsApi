package com.rupp.tola.dev.scoring_management_system.service;

import com.rupp.tola.dev.scoring_management_system.dto.response.AttendanceAdminApproveResponse;
import com.rupp.tola.dev.scoring_management_system.entity.Attendance;
import com.rupp.tola.dev.scoring_management_system.entity.AttendanceRequest;

import java.util.List;
import java.util.UUID;

public interface AttendanceService {

    Attendance create(Attendance request);

    List<Attendance> findAll();

    List<AttendanceAdminApproveResponse> getAll();

    AttendanceRequest createAttendanceStaffRequest( AttendanceRequest attendanceRequest);

    List<AttendanceRequest> GetAllAttendanceRequests();

    AttendanceRequest  approveAttendanceStaffRequest(UUID id, AttendanceRequest request);
}
