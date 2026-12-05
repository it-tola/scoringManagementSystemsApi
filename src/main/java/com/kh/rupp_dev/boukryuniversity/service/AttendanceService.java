package com.kh.rupp_dev.boukryuniversity.service;

import com.kh.rupp_dev.boukryuniversity.dto.request.SaveAttendanceRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.ClassScheduleAttendanceResponse;
import com.kh.rupp_dev.boukryuniversity.dto.response.StudentAttendanceViewResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AttendanceService {

    ClassScheduleAttendanceResponse getClassScheduleAttendance(UUID scheduleId, LocalDate sessionDate);

    ClassScheduleAttendanceResponse saveAttendance(SaveAttendanceRequest request);

    List<StudentAttendanceViewResponse> getAllStudentAttendance();
}
