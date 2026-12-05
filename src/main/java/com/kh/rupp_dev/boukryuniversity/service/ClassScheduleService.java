package com.kh.rupp_dev.boukryuniversity.service;

import com.kh.rupp_dev.boukryuniversity.dto.response.WeeklyClassScheduleResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ClassScheduleService {

    List<WeeklyClassScheduleResponse> getWeeklySchedule(LocalDate startDate, LocalDate endDate);

    List<WeeklyClassScheduleResponse> getAvailableClasses(LocalDate date, UUID departmentId, UUID subjectId, UUID classId);
}
