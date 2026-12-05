package com.kh.rupp_dev.boukryuniversity.dto.response;

import com.kh.rupp_dev.boukryuniversity.constant.AutoAttendanceAction;
import com.kh.rupp_dev.boukryuniversity.constant.HolidayType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class HolidayConfigResponse {
    private UUID id;
    private String nameEn;
    private String nameKh;
    private String khmerLunarLabel;
    private LocalDate startDate;
    private LocalDate endDate;
    private HolidayType type;
    private UUID departmentId;
    private String departmentName;
    private AutoAttendanceAction autoAttendanceAction;
    private boolean active;
    private boolean seeded;
}
