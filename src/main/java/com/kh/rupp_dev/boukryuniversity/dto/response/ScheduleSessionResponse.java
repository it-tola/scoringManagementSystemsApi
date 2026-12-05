package com.kh.rupp_dev.boukryuniversity.dto.response;

import com.kh.rupp_dev.boukryuniversity.constant.ClassSessionStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class ScheduleSessionResponse {
    private UUID scheduleId;
    private LocalDate sessionDate;
    private ClassSessionStatus status;
    private String cancellationReason;
    private String holidayNameEn;
    private String holidayNameKh;
    private boolean attendanceProcessed;
    private boolean manualOverride;
}
