package com.kh.rupp_dev.boukryuniversity.dto.response;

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
public class StudentAttendanceViewResponse {

    private UUID classId;
    private UUID subjectId;
    private String className;
    private String subjectName;
    private UUID student;
    private String khFirstName;
    private String khLastName;
    private String enFirstName;
    private String enLastName;
    private UUID instructorId;
    private String fullName;
    private String status;
    private boolean idDeleted;
    private LocalDate createAt;
}
