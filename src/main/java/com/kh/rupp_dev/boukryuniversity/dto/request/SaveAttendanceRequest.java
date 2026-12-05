package com.kh.rupp_dev.boukryuniversity.dto.request;

import com.kh.rupp_dev.boukryuniversity.constant.AttendanceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
public class SaveAttendanceRequest {

    private UUID scheduleId;

    @NotNull(message = "Class ID is required")
    private UUID classId;

    @NotNull(message = "Subject ID is required")
    private UUID subjectId;

    @NotNull(message = "Session date is required")
    private LocalDate sessionDate;

    private UUID instructorId;

    @NotEmpty(message = "Attendance records must not be empty")
    @Valid
    private List<StudentAttendanceRecordRequest> records;

    @Data
    public static class StudentAttendanceRecordRequest {
        @NotNull(message = "Student ID is required")
        private UUID studentId;

        @NotNull(message = "Attendance status is required")
        private AttendanceStatus status;

        @Size(max = 500, message = "Remarks must be 500 characters or fewer")
        private String remarks;
    }
}
