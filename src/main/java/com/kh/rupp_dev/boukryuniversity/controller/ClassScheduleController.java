package com.kh.rupp_dev.boukryuniversity.controller;

import com.kh.rupp_dev.boukryuniversity.dto.response.WeeklyClassScheduleResponse;
import com.kh.rupp_dev.boukryuniversity.dto.request.MarkNoClassRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.ScheduleSessionResponse;
import com.kh.rupp_dev.boukryuniversity.entity.User;
import com.kh.rupp_dev.boukryuniversity.payload.SingleResponse;
import com.kh.rupp_dev.boukryuniversity.service.ClassScheduleService;
import com.kh.rupp_dev.boukryuniversity.service.SessionProcessingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/class-schedules")
@RequiredArgsConstructor
public class ClassScheduleController {

    private final ClassScheduleService classScheduleService;
    private final SessionProcessingService sessionProcessingService;

    @GetMapping("/weekly")
    public ResponseEntity<SingleResponse<List<WeeklyClassScheduleResponse>>> getWeeklySchedule(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        List<WeeklyClassScheduleResponse> schedule = classScheduleService.getWeeklySchedule(startDate, endDate);
        return ResponseEntity.ok(SingleResponse.success("Successfully retrieved weekly class schedule.", schedule));
    }

    @GetMapping("/available")
    public ResponseEntity<SingleResponse<List<WeeklyClassScheduleResponse>>> getAvailableClasses(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID subjectId,
            @RequestParam(required = false) UUID classId
    ) {
        List<WeeklyClassScheduleResponse> classes = classScheduleService.getAvailableClasses(date, departmentId, subjectId, classId);
        return ResponseEntity.ok(SingleResponse.success("Successfully retrieved available classes.", classes));
    }

    @PutMapping("/{scheduleId}/sessions/{sessionDate}/no-class")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<SingleResponse<ScheduleSessionResponse>> markTeacherNoClass(
            @PathVariable UUID scheduleId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sessionDate,
            @Valid @RequestBody MarkNoClassRequest request,
            @AuthenticationPrincipal User actor
    ) {
        ScheduleSessionResponse response = sessionProcessingService.markTeacherNoClass(scheduleId, sessionDate, request, actor);
        return ResponseEntity.ok(SingleResponse.success("Class session marked as no class.", response));
    }

    @PutMapping("/{scheduleId}/sessions/{sessionDate}/override")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SingleResponse<ScheduleSessionResponse>> overrideClassSession(
            @PathVariable UUID scheduleId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sessionDate,
            @AuthenticationPrincipal User actor
    ) {
        ScheduleSessionResponse response = sessionProcessingService.overrideSession(scheduleId, sessionDate, actor);
        return ResponseEntity.ok(SingleResponse.success("Class session reopened for manual attendance.", response));
    }
}
