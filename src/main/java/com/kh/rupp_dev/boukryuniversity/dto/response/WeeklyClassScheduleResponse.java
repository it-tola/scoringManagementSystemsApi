package com.kh.rupp_dev.boukryuniversity.dto.response;

import com.kh.rupp_dev.boukryuniversity.constant.ClassSessionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeeklyClassScheduleResponse {

    private UUID scheduleId;
    private String courseName;
    private UUID subjectId;
    private String subjectName;
    private UUID semesterId;
    private String semesterName;
    private UUID classId;
    private String className;
    private UUID instructorId;
    private String instructorName;
    private String dayOfWeek;
    private LocalDate sessionDate;
    private String startTime;
    private String endTime;
    private long durationMinutes;
    private String room;
    private String attendanceStatus;
    private UUID departmentId;
    private int studentCount;
    private String subjectCode;
    private ClassSessionStatus sessionStatus;
    private String cancellationReason;
    private String holidayNameEn;
    private String holidayNameKh;
    private boolean attendanceProcessed;
    private boolean manualOverride;
}
