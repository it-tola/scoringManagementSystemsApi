package com.kh.rupp_dev.boukryuniversity.dto.request;

import com.kh.rupp_dev.boukryuniversity.constant.AutoAttendanceAction;
import com.kh.rupp_dev.boukryuniversity.constant.HolidayType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class HolidayConfigRequest {
    @NotBlank
    @Size(max = 150)
    private String nameEn;
    @Size(max = 150)
    private String nameKh;
    @Size(max = 150)
    private String khmerLunarLabel;
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    @NotNull
    private HolidayType type;
    private UUID departmentId;
    @NotNull
    private AutoAttendanceAction autoAttendanceAction = AutoAttendanceAction.SKIP;
    private boolean active = true;
}
