package com.kh.rupp_dev.boukryuniversity.service;

import com.kh.rupp_dev.boukryuniversity.dto.request.HolidayConfigRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.HolidayConfigResponse;
import com.kh.rupp_dev.boukryuniversity.dto.response.HolidaySeedResponse;

import java.util.List;
import java.util.UUID;

public interface HolidayConfigService {
    List<HolidayConfigResponse> getAll(Integer year, UUID departmentId);
    HolidayConfigResponse create(HolidayConfigRequest request);
    HolidayConfigResponse update(UUID id, HolidayConfigRequest request);
    void delete(UUID id);
    HolidaySeedResponse seedCambodiaHolidays(int year);
}
