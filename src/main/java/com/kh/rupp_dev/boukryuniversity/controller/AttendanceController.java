package com.kh.rupp_dev.boukryuniversity.controller;

import com.kh.rupp_dev.boukryuniversity.dto.request.SaveAttendanceRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.ClassScheduleAttendanceResponse;
import com.kh.rupp_dev.boukryuniversity.dto.response.StudentAttendanceViewResponse;
import com.kh.rupp_dev.boukryuniversity.payload.SingleResponse;
import com.kh.rupp_dev.boukryuniversity.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping("/students")
    public ResponseEntity<SingleResponse<List<StudentAttendanceViewResponse>>> getAllStudentAttendance() {
        List<StudentAttendanceViewResponse> records = attendanceService.getAllStudentAttendance();
        return ResponseEntity.ok(SingleResponse.success("Successfully retrieved student attendance records.", records));
    }

    @GetMapping("/class-schedule/{scheduleId}")
    public ResponseEntity<SingleResponse<ClassScheduleAttendanceResponse>> getClassScheduleAttendance(
            @PathVariable UUID scheduleId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        ClassScheduleAttendanceResponse response = attendanceService.getClassScheduleAttendance(scheduleId, date);
        return ResponseEntity.ok(SingleResponse.success("Successfully retrieved class attendance details.", response));
    }

    @PostMapping
    public ResponseEntity<SingleResponse<ClassScheduleAttendanceResponse>> saveAttendance(
            @Valid @RequestBody SaveAttendanceRequest request
    ) {
        ClassScheduleAttendanceResponse response = attendanceService.saveAttendance(request);
        return ResponseEntity.ok(SingleResponse.success("Attendance saved successfully.", response));
    }
}
