package com.kh.rupp_dev.boukryuniversity.dto.response;

import com.kh.rupp_dev.boukryuniversity.constant.ClassSessionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassScheduleAttendanceResponse {

    private UUID scheduleId;
    private LocalDate sessionDate;
    private UUID classId;
    private String className;
    private UUID subjectId;
    private String subjectName;
    private String courseName;
    private UUID instructorId;
    private String instructorName;
    private String startTime;
    private String endTime;
    private String room;
    private boolean alreadySubmitted;
    private ClassSessionStatus sessionStatus;
    private String cancellationReason;
    private String holidayNameEn;
    private String holidayNameKh;
    private boolean readOnly;
    private List<StudentAttendanceItem> students;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentAttendanceItem {
        private UUID studentId;
        private String studentCode;
        private String khFirstName;
        private String khLastName;
        private String enFirstName;
        private String enLastName;
        private String gender;
        private String status;
        private String remarks;
    }
}
