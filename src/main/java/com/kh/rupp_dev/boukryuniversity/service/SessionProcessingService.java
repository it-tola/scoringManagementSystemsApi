package com.kh.rupp_dev.boukryuniversity.service;

import com.kh.rupp_dev.boukryuniversity.dto.request.MarkNoClassRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.ScheduleSessionResponse;
import com.kh.rupp_dev.boukryuniversity.entity.User;

import java.time.LocalDate;
import java.util.UUID;

public interface SessionProcessingService {
    void processDate(LocalDate date);
    ScheduleSessionResponse getSession(UUID scheduleId, LocalDate date);
    ScheduleSessionResponse markTeacherNoClass(UUID scheduleId, LocalDate date, MarkNoClassRequest request, User actor);
    ScheduleSessionResponse overrideSession(UUID scheduleId, LocalDate date, User actor);
    void markAttendanceCompleted(UUID scheduleId, LocalDate date);
}
