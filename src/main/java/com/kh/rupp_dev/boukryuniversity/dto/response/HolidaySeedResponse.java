package com.kh.rupp_dev.boukryuniversity.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class HolidaySeedResponse {
    private int year;
    private int createdCount;
    private int existingCount;
    private List<Integer> supportedYears;
}
